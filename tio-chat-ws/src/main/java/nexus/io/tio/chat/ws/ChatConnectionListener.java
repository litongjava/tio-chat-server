package nexus.io.tio.chat.ws;

import lombok.extern.slf4j.Slf4j;
import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.common.context.LoginSession;
import nexus.io.tio.chat.common.ws.OnlineService;
import nexus.io.tio.chat.common.ws.WsSessions;
import nexus.io.tio.chat.ws.call.CallService;
import nexus.io.tio.core.ChannelContext;
import nexus.io.tio.core.DefaultAioListener;
import nexus.io.tio.core.Tio;

/**
 * 连接关闭时（主动关闭、心跳超时、网络中断）同步下线状态
 */
@Slf4j
public class ChatConnectionListener extends DefaultAioListener {

  @Override
  public void onBeforeClose(ChannelContext channelContext, Throwable throwable, String remark, boolean isRemove) {
    LoginSession session = WsSessions.get(channelContext);
    if (session == null) {
      return;
    }
    try {
      boolean disconnected = Aop.get(OnlineService.class).offline(session.getUid(), session.getClientId(),
          () -> hasOtherConnection(channelContext, session));
      if (disconnected) {
        Aop.get(CallService.class).leaveAll(session.getUid());
      }
    } catch (Exception e) {
      log.error("sync offline failed, uid={}", session.getUid(), e);
    }
  }

  static boolean hasOtherConnection(ChannelContext closing, LoginSession session) {
    String group = WsSessions.deviceGroup(session.getUid(), session.getClientId());
    var channels = Tio.getByGroup(closing.getTioConfig(), group);
    // onBeforeClose 先于 Tio 移除分组成员，不能仅凭连接数判断。
    return channels != null && channels.getObj().stream()
        .anyMatch(c -> c != closing && !c.isWaitingClose && !c.isClosed && !c.isRemoved);
  }
}
