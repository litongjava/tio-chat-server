package nexus.io.tio.chat.oauth.handler;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.common.model.oauth.PasswordUpdateReq;
import nexus.io.tio.chat.oauth.service.RegisterService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** PUT /api/oauth/anyTenant/password */
public class UpdatePasswordHandler {
  public HttpResponse handle(HttpRequest request) {
    PasswordUpdateReq req = ParameterValidationUtils.parseBody(request, PasswordUpdateReq.class);
    RegisterService registerService = Aop.get(RegisterService.class);
    return ChatResp.ok(registerService.updatePassword(req));
  }
}
