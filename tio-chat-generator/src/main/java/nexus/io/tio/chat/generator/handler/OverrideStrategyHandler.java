package nexus.io.tio.chat.generator.handler;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.generator.service.GenCodeService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** GET /api/generator/defGenTable/getDefFileOverrideStrategy 默认的文件覆盖策略 */
public class OverrideStrategyHandler {

  public HttpResponse handle(HttpRequest request) {
    return ChatResp.ok(GenCodeService.defaultStrategies());
  }
}
