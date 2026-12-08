package nexus.io.tio.chat.oauth.handler;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.common.service.oauth.DefUserService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** GET /api/oauth/anyTenant/checkMobile */
public class CheckMobileHandler {
  public HttpResponse handle(HttpRequest request) {
    String mobile = request.getParam("mobile");
    ParameterValidationUtils.notBlank(mobile, "手机号不能为空");
    DefUserService defUserService = Aop.get(DefUserService.class);
    return ChatResp.ok(defUserService.existsMobile(mobile));
  }
}
