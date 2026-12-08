package nexus.io.tio.chat.base.handler;

import java.util.List;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.common.service.base.crud.CrudDef;
import nexus.io.tio.chat.common.service.base.crud.CrudService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.Values;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;
import nexus.io.tio.utils.json.JsonUtils;

/** DELETE /api/base/defTenant/deleteAll */
public class TenantDeleteAllHandler {
  public HttpResponse handle(HttpRequest request) {
    List<Long> ids = request.getBodyString() == null || request.getBodyString().isBlank() ? List.of() : Values.toLongList(JsonUtils.parseArray(request.getBodyString(), Object.class));
    return ChatResp.ok(Aop.get(CrudService.class).delete(CrudDef.of("/defTenant", "def_tenant"), ids));
  }
}
