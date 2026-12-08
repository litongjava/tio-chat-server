package nexus.io.tio.chat.oauth.handler;

import nexus.io.tio.chat.common.facade.Facades;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** GET /api/oauth/anyTenant/menu/initRoute：不需要登录的公共路由 */
public class MenuInitRouteHandler {
  public HttpResponse handle(HttpRequest request) {
    return ChatResp.ok(Facades.base().constantRoutes(ParameterValidationUtils.optionalLong(request, "applicationId")));
  }
}
