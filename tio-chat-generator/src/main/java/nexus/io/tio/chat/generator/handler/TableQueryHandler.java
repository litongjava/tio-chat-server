package nexus.io.tio.chat.generator.handler;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.generator.service.GenTableService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** POST /api/generator/defGenTable/query 查询表配置 */
public class TableQueryHandler {

  public HttpResponse handle(HttpRequest request) {
    return ChatResp.ok(Aop.get(GenTableService.class).query(ParameterValidationUtils.bodyKv(request)));
  }
}
