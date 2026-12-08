package nexus.io.tio.chat.ai.handler;


import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.ai.service.AiCrudService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** DELETE /api/ai/chat/conversation/delete-by-admin */
public class AiChatConversationDeleteByAdminHandler {
  public HttpResponse handle(HttpRequest request) {
    AiCrudService crud = Aop.get(AiCrudService.class);
    Long id = ParameterValidationUtils.requiredLong(request, "id");
    return ChatResp.ok(crud.delete("ai_chat_conversation", id, null));
  }
}
