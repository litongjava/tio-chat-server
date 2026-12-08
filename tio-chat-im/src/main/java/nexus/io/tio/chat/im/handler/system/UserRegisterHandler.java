package nexus.io.tio.chat.im.handler.system;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.im.service.ImUserService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** POST /api/im/user/register */
public class UserRegisterHandler {
  public HttpResponse handle(HttpRequest request) {
    return ChatResp.ok(Aop.get(ImUserService.class).registerFromOauth(ParameterValidationUtils.bodyKv(request)));
  }
}
