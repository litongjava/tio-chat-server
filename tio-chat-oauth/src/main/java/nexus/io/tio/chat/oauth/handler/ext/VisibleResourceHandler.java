package nexus.io.tio.chat.oauth.handler.ext;

import nexus.io.tio.chat.common.facade.Facades;
import nexus.io.tio.chat.common.context.LoginContext;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** GET /api/oauth/anyone/visible/resource */
public class VisibleResourceHandler {
  public HttpResponse handle(HttpRequest request) {
    Long employeeId = ParameterValidationUtils.optionalLong(request, "employeeId");
    Long applicationId = ParameterValidationUtils.optionalLong(request, "applicationId");
    return ChatResp.ok(Facades.base().visibleResource(employeeId == null ? LoginContext.uid() : employeeId, applicationId));
  }
}
