package nexus.io.tio.chat.base.handler;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.base.service.BaseAdminService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** PUT /api/base/defResource/moveResource */
public class ResourceMoveHandler {
  public HttpResponse handle(HttpRequest request) {
    Long id = ParameterValidationUtils.requiredLong(request, "id");
    Aop.get(BaseAdminService.class).moveResource(id, ParameterValidationUtils.optionalLong(request, "parentId"));
    return ChatResp.ok();
  }
}
