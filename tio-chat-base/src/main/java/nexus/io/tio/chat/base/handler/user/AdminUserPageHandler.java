package nexus.io.tio.chat.base.handler.user;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.base.service.AdminUserService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** GET /api/base/user/page */
public class AdminUserPageHandler {
  public HttpResponse handle(HttpRequest request) {
    AdminUserService service = Aop.get(AdminUserService.class);
    return ChatResp.ok(service.page(request.getParam("pageNum"), request.getParam("pageSize"), request.getParam("keyword"), request.getParam("state")));
  }
}
