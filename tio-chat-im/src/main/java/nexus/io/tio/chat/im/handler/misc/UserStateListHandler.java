package nexus.io.tio.chat.im.handler.misc;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.im.service.ImExtraService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** GET /api/im/user/state/list */
public class UserStateListHandler {
  public HttpResponse handle(HttpRequest request) {
    ImExtraService service = Aop.get(ImExtraService.class);
    return ChatResp.ok(service.states());
  }
}
