package nexus.io.tio.chat.generator.handler;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.generator.model.ProjectGenerateReq;
import nexus.io.tio.chat.generator.service.GenProjectService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** POST /api/generator/defGenProject/generator 生成项目到本地目录，只有开发环境可用 */
public class ProjectGenerateHandler {

  public HttpResponse handle(HttpRequest request) {
    ProjectGenerateReq req = ParameterValidationUtils.parseBody(request, ProjectGenerateReq.class);
    return ChatResp.ok(Aop.get(GenProjectService.class).generate(req));
  }
}
