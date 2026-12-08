package nexus.io.tio.chat.base.handler;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.base.service.BaseExtService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** GET /api/base/anyone/findMyApplication */
public class FindMyApplicationHandler {
  public HttpResponse handle(HttpRequest request) {
    return ChatResp.ok(Aop.get(BaseExtService.class).myApplications(request.getParam("name")));
  }
}
