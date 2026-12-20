package nexus.io.tio.chat.ws;

import java.util.Map;

import com.jfinal.kit.Kv;

import lombok.extern.slf4j.Slf4j;
import nexus.io.tio.chat.common.context.LoginSession;
import nexus.io.tio.core.ChannelContext;
import nexus.io.tio.utils.json.JsonUtils;
import nexus.io.tio.websocket.server.handler.WsMessageRouter;

/**
 * 按 type 分发上行消息：2 心跳，4~14 音视频信令，15 ACK，16 已读
 */
@Slf4j
public class WsMessageDispatcher {
  public static final int HEARTBEAT = 2;
  private static final WsMessageRouter<LoginSession, Kv> ROUTER = new WsMessageRouter<>();

  public static void register(int type, WsMessageProcessor processor) {
    if (type != HEARTBEAT) {
      ROUTER.register(type, processor::process);
    }
  }

  public void dispatch(ChannelContext channelContext, LoginSession session, String text) {
    Kv frame;
    try {
      frame = JsonUtils.parse(text, Kv.class);
    } catch (Exception e) {
      log.warn("invalid ws frame: {}", text);
      return;
    }
    if (frame == null || frame.get("type") == null) {
      return;
    }
    Object type = frame.get("type");
    if (!ROUTER.dispatch(type, channelContext, session, () -> parseData(frame.get("data")))
        && !Integer.toString(HEARTBEAT).equals(type.toString())) {
      log.debug("no processor for ws type {}", type);
    }
  }

  @SuppressWarnings("unchecked")
  private static Kv parseData(Object raw) {
    Kv data = Kv.create();
    if (raw instanceof Map) {
      data.set((Map<Object, Object>) raw);
    } else if (raw instanceof String && !((String) raw).isBlank()) {
      Kv parsed = JsonUtils.parse((String) raw, Kv.class);
      if (parsed != null) {
        data = parsed;
      }
    }
    return data;
  }
}
