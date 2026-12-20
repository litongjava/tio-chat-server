package nexus.io.tio.chat.common.ws;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import nexus.io.hook.HookCan;
import nexus.io.redis.Redis;
import nexus.io.tio.boot.extension.websocket.RedisWebSocketRelay;
import nexus.io.tio.boot.server.TioBootServer;
import nexus.io.tio.chat.common.model.ws.WsBaseResp;
import nexus.io.tio.utils.json.JsonUtils;

public class PushService {
  public static final String CHANNEL = "chat:ws:push";
  public static final String NODE_ID = "ws" + UUID.randomUUID().toString().replace("-", "");
  private final RedisWebSocketRelay relay = new RedisWebSocketRelay(CHANNEL, NODE_ID, Redis::use,
      () -> TioBootServer.me().getServerTioConfig());

  public void push(WsBaseResp msg, Collection<Long> uids) {
    if (uids != null && !uids.isEmpty()) {
      relay.sendToUsers(uids, JsonUtils.toJson(msg));
    }
  }

  public void push(WsBaseResp msg, Long uid) {
    if (uid != null) {
      push(msg, List.of(uid));
    }
  }

  public void pushToDevice(WsBaseResp msg, long uid, String clientId) {
    relay.sendToGroup(WsSessions.deviceGroup(uid, clientId), JsonUtils.toJson(msg));
  }

  public void unbindToken(String token) {
    relay.unbindToken(token);
  }

  public void subscribe() {
    relay.subscribe();
    HookCan.me().addDestroyMethod(relay::close);
  }
}
