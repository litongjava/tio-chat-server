package nexus.io.tio.chat.base.handler;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.base.service.OnlineUserService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** POST /api/base/defUser/onlineUsers/kickout */
public class OnlineUserKickoutHandler {
  public HttpResponse handle(HttpRequest request) {
    return ChatResp.ok(Aop.get(OnlineUserService.class).logout(ParameterValidationUtils.optionalLong(request, "userId"), request.getParam("token")));
  }
}
