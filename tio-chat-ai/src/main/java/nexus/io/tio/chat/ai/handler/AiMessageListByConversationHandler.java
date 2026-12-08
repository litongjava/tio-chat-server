package nexus.io.tio.chat.ai.handler;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.common.context.LoginContext;
import nexus.io.tio.chat.ai.service.AiChatService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** GET /api/ai/chat/message/list-by-conversation-id */
public class AiMessageListByConversationHandler {
  public HttpResponse handle(HttpRequest request) {
    return ChatResp.ok(Aop.get(AiChatService.class).messages(LoginContext.uid(), ParameterValidationUtils.requiredLong(request, "conversationId")));
  }
}
