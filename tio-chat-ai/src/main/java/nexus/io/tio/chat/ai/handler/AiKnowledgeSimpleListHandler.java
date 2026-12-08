package nexus.io.tio.chat.ai.handler;


import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.ai.service.AiCrudService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** GET /api/ai/knowledge/simple-list */
public class AiKnowledgeSimpleListHandler {
  public HttpResponse handle(HttpRequest request) {
    AiCrudService crud = Aop.get(AiCrudService.class);
    return ChatResp.ok(crud.list("ai_knowledge", "status=0 order by id"));
  }
}
