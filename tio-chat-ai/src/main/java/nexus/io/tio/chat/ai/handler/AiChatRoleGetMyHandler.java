package nexus.io.tio.chat.ai.handler;


import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.ai.service.AiCrudService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** GET /api/ai/chat-role/get-my */
public class AiChatRoleGetMyHandler {
  public HttpResponse handle(HttpRequest request) {
    AiCrudService crud = Aop.get(AiCrudService.class);
    Long id = ParameterValidationUtils.requiredLong(request, "id");
    return ChatResp.ok(crud.get("ai_chat_role", id, crud.uid()));
  }
}
