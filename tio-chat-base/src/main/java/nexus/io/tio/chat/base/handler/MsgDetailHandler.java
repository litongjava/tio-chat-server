package nexus.io.tio.chat.base.handler;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.base.service.BaseExtService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.Values;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** GET /api/base/extendMsg/{id:[0-9]+} */
public class MsgDetailHandler {
  public HttpResponse handle(HttpRequest request) {
    Long id = Values.toLong(request.getPathVar("id"));
    return ChatResp.ok(Aop.get(BaseExtService.class).msgDetail(id));
  }
}
