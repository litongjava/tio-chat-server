package nexus.io.tio.chat.base.handler;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.base.service.BaseAdminService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** POST /api/base/defArea/lazyList */
public class AreaLazyListHandler {
  public HttpResponse handle(HttpRequest request) {
    Long parentId = ParameterValidationUtils.optionalLong(request, "parentId");
    return ChatResp.ok(Aop.get(BaseAdminService.class).areaLazyList(parentId == null ? 0L : parentId));
  }
}
