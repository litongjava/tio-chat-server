package nexus.io.tio.chat.ai.handler;

import com.jfinal.kit.Kv;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.common.context.LoginContext;
import nexus.io.tio.chat.ai.service.AiChatService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.chat.common.utils.Values;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** DELETE /api/ai/chat/message/delete-by-conversation-id */
public class AiMessageDeleteByConversationHandler {
  public HttpResponse handle(HttpRequest request) {
    Kv body = ParameterValidationUtils.bodyKv(request);
    Long conversationId = Values.toLong(body.get("id")) != null ? Values.toLong(body.get("id")) : Values.toLong(body.get("conversationId"));
    if (conversationId == null) {
      conversationId = ParameterValidationUtils.optionalLong(request, "conversationId");
    }
    return ChatResp.ok(Aop.get(AiChatService.class).deleteMessagesByConversation(LoginContext.uid(), conversationId));
  }
}
