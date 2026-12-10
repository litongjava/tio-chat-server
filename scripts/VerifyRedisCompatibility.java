import java.util.List;
import java.util.Set;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import nexus.io.redis.Redis;
import nexus.io.redis.RedisPlugin;
import nexus.io.tio.chat.common.consts.RedisKeys;
import nexus.io.tio.chat.common.context.LoginSession;
import nexus.io.tio.chat.common.service.oauth.TokenService;
import nexus.io.tio.chat.common.ws.OnlineService;

// Run against a disposable Redis instance without ZMSCORE or GETDEL, with an empty DB 0:
// java -cp tio-chat-all/target/tio-chat-server.jar scripts/VerifyRedisCompatibility.java <port>
class VerifyRedisCompatibility {
  public static void main(String[] args) throws Exception {
    var redis = new RedisPlugin("qa", "127.0.0.1", Integer.parseInt(args[0]));
    redis.start();
    try {
      if (Redis.call(j -> j.dbSize()) != 0) {
        throw new IllegalStateException("expected an empty disposable Redis database");
      }
      var service = new OnlineService();
      Redis.call(j -> j.zadd(RedisKeys.GLOBAL_USERS_ONLINE, 0, "42"));
      if (!service.onlineOf(List.of(17L, 42L, 42L)).equals(Set.of(42L))
          || !service.onlineOf(List.of(17L)).isEmpty() || !service.onlineOf(List.of()).isEmpty()) {
        throw new AssertionError("unexpected online set");
      }
      System.out.println("PASS: mixed, zero-score, duplicate, offline and empty inputs");
      Redis.call(j -> j.zrem(RedisKeys.GLOBAL_USERS_ONLINE, "42"));

      var tokens = new TokenService();
      var token = tokens.createRefreshToken(LoginSession.builder().uid(42L).build());
      var start = new CyclicBarrier(2);
      try (var workers = Executors.newFixedThreadPool(2)) {
        java.util.concurrent.Callable<Boolean> consume = () -> {
          start.await();
          var session = tokens.consumeRefreshToken(token);
          return session != null && session.getUid() == 42L;
        };
        var first = workers.submit(consume);
        var second = workers.submit(consume);
        if (first.get().equals(second.get()) || tokens.consumeRefreshToken(token) != null) {
          throw new AssertionError("expected exactly one successful refresh");
        }
      }
      System.out.println("PASS: only one concurrent consumer received the session and replay was rejected");
    } finally {
      redis.stop();
    }
  }
}
