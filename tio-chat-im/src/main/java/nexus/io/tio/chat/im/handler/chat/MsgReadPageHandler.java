package nexus.io.tio.chat.im.handler.chat;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.common.context.LoginContext;
import nexus.io.tio.chat.im.service.chat.ChatService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** GET /api/im/chat/msg/read/page */
public class MsgReadPageHandler {
  public HttpResponse handle(HttpRequest request) {
    Long msgId = ParameterValidationUtils.requiredLong(request, "msgId");
    Long searchType = ParameterValidationUtils.optionalLong(request, "searchType");
    int pageSize = ParameterValidationUtils.optionalInt(request, "pageSize", 10);
    ChatService chatService = Aop.get(ChatService.class);
    return ChatResp.ok(chatService.readPage(LoginContext.uid(), msgId, searchType, request.getParam("cursor"), pageSize));
  }
}
