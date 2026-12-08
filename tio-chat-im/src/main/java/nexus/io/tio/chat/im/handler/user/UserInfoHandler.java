package nexus.io.tio.chat.im.handler.user;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.common.context.LoginContext;
import nexus.io.tio.chat.im.service.ImUserInfoService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** GET /api/im/user/userInfo */
public class UserInfoHandler {
  public HttpResponse handle(HttpRequest request) {
    ImUserInfoService service = Aop.get(ImUserInfoService.class);
    return ChatResp.ok(service.getUserInfo(LoginContext.uid()));
  }
}
