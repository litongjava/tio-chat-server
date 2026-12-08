package nexus.io.tio.chat.common.handler.base.crud;

import com.jfinal.kit.Kv;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.common.service.base.crud.CrudDef;
import nexus.io.tio.chat.common.service.base.crud.CrudService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.chat.common.utils.Values;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** GET {path}/{id} 单条查询 */
public class CrudGetHandler {
  private final CrudDef def;

  public CrudGetHandler(CrudDef def) {
    this.def = def;
  }

  public HttpResponse handle(HttpRequest request) {
    Long id = Values.toLong(request.getPathVar("id"));
    ParameterValidationUtils.required(id, "id不能为空");
    return ChatResp.ok(Aop.get(CrudService.class).getWithDetail(def, id));
  }
}
