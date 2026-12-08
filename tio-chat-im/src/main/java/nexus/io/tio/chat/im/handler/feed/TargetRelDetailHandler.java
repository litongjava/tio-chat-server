package nexus.io.tio.chat.im.handler.feed;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.common.context.LoginContext;
import nexus.io.tio.chat.im.service.feed.TargetService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** GET /api/im/target/rel/detail */
public class TargetRelDetailHandler {
  public HttpResponse handle(HttpRequest request) {
    Long friendId = ParameterValidationUtils.requiredLong(request, "friendId");
    TargetService targetService = Aop.get(TargetService.class);
    return ChatResp.ok(targetService.relDetail(LoginContext.uid(), friendId));
  }
}
