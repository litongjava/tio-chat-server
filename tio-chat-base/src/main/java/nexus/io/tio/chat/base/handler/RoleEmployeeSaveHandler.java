package nexus.io.tio.chat.base.handler;

import java.util.List;

import com.jfinal.kit.Kv;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.base.service.BaseAdminService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.chat.common.utils.Values;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** POST /api/base/baseRole/roleEmployee */
public class RoleEmployeeSaveHandler {
  public HttpResponse handle(HttpRequest request) {
    Kv body = ParameterValidationUtils.bodyKv(request);
    List<Long> employeeIds = body.get("employeeIdList") instanceof List ? Values.toLongList((List<?>) body.get("employeeIdList")) : List.of();
    return ChatResp.ok(Aop.get(BaseAdminService.class).saveRoleEmployees(Values.toLong(body.get("roleId")), employeeIds, Values.toBool(body.get("flag"))));
  }
}
