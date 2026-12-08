package nexus.io.tio.chat.base.handler;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.base.service.BaseExtService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** POST /api/base/anyone/defTenant/updateStatus */
public class AnyoneTenantUpdateStatusHandler {
  public HttpResponse handle(HttpRequest request) {
    Long id = ParameterValidationUtils.requiredLong(request, "id");
    int status = ParameterValidationUtils.optionalInt(request, "status", -1);
    ParameterValidationUtils.isTrue(status >= 0, "请传递状态值");
    return ChatResp.ok(Aop.get(BaseExtService.class).updateTenantStatus(id, status));
  }
}
