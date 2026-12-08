package nexus.io.tio.chat.base.handler.user;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.base.service.AdminUserService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** POST /api/base/user/updateState */
public class AdminUserUpdateStateHandler {
  public HttpResponse handle(HttpRequest request) {
    AdminUserService service = Aop.get(AdminUserService.class);
    return ChatResp.ok(service.updateState(ParameterValidationUtils.bodyKv(request)));
  }
}
