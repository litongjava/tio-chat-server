package nexus.io.tio.chat.common.service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import lombok.extern.slf4j.Slf4j;
import nexus.io.hook.HookCan;
import nexus.io.redis.Redis;
import nexus.io.redis.RedisDelayQueue;
import nexus.io.tio.utils.thread.TioThreadUtils;

/**
 * 相同 key 再次安排会覆盖旧任务。失败或租约到期后可再次领取，处理器需支持重复执行。
 */
@Slf4j
public class DelayedTaskService {
  private static final String QUEUE = "chat:delayed:queue:";
  private static final String PAYLOAD = "chat:delayed:payload:";
  private static final long POLL_MILLIS = 500;
  private static final long LEASE_MILLIS = 60000;
  private static final long RETRY_MILLIS = 10000;
  private static final int BATCH = 100;

  private final Map<String, Consumer<String>> handlers = new ConcurrentHashMap<>();
  private ScheduledExecutorService poller;

  /** 登记任务类型的处理器，并开始轮询这个类型 */
  public synchronized void register(String type, Consumer<String> handler) {
    handlers.put(type, handler);
    if (poller == null) {
      poller = Executors.newSingleThreadScheduledExecutor(runnable -> {
        Thread thread = new Thread(runnable, "chat-delayed-task");
        thread.setDaemon(true);
        return thread;
      });
      poller.scheduleWithFixedDelay(this::poll, POLL_MILLIS, POLL_MILLIS, TimeUnit.MILLISECONDS);
      HookCan.me().addDestroyMethod(poller::shutdownNow);
    }
  }

  public void schedule(String type, String key, String payload, long delayMillis) {
    queue(type).schedule(key, payload, delayMillis);
  }

  public void cancel(String type, String key) {
    queue(type).cancel(key);
  }

  private RedisDelayQueue queue(String type) {
    return new RedisDelayQueue(Redis.use(), QUEUE + type, PAYLOAD + type);
  }

  private void poll() {
    for (Map.Entry<String, Consumer<String>> entry : handlers.entrySet()) {
      try {
        pollType(entry.getKey(), entry.getValue());
      } catch (Exception e) {
        log.error("poll delayed tasks of {} failed", entry.getKey(), e);
      }
    }
  }

  private void pollType(String type, Consumer<String> handler) {
    RedisDelayQueue queue = queue(type);
    for (RedisDelayQueue.Task task : queue.claimDue(BATCH, LEASE_MILLIS)) {
      TioThreadUtils.submit(() -> {
        try {
          handler.accept(task.getPayload());
          queue.ack(task);
        } catch (Exception e) {
          log.error("delayed task of {} failed: {}", type, task.getKey(), e);
          queue.retry(task, RETRY_MILLIS);
        }
      });
    }
  }
}
