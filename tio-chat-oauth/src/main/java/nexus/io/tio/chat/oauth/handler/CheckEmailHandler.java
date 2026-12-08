package nexus.io.tio.chat.oauth.handler;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.oauth.service.RegisterService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** GET /api/oauth/anyTenant/checkEmail */
public class CheckEmailHandler {
  public HttpResponse handle(HttpRequest request) {
    String email = request.getParam("email");
    ParameterValidationUtils.notBlank(email, "邮箱不能为空");
    RegisterService registerService = Aop.get(RegisterService.class);
    return ChatResp.ok(registerService.checkEmail(email));
  }
}
