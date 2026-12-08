package nexus.io.tio.chat.oauth.handler;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.common.model.oauth.RegisterParam;
import nexus.io.tio.chat.oauth.service.RegisterService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** POST /api/oauth/anyTenant/registerByMobile */
public class RegisterByMobileHandler {
  public HttpResponse handle(HttpRequest request) {
    RegisterParam param = ParameterValidationUtils.parseBody(request, RegisterParam.class);
    RegisterService registerService = Aop.get(RegisterService.class);
    return ChatResp.ok(registerService.registerByMobile(param));
  }
}
