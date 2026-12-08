package nexus.io.tio.chat.base.handler;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.base.service.BaseAdminService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** DELETE /api/base/baseLoginLog/clear */
public class BaseLoginLogClearHandler {
  public HttpResponse handle(HttpRequest request) {
    int type = ParameterValidationUtils.optionalInt(request, "type", 1);
    return ChatResp.ok(Aop.get(BaseAdminService.class).clearLog("def_login_log", type));
  }
}
