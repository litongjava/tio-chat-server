package nexus.io.tio.chat.ai.handler;

import java.util.Set;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.ai.service.AiCrudService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.RequestParams;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** GET /api/ai/knowledge/document/page */
public class AiKnowledgeDocumentPageHandler {
  public HttpResponse handle(HttpRequest request) {
    AiCrudService crud = Aop.get(AiCrudService.class);
    return ChatResp.ok(crud.page("ai_knowledge_document", RequestParams.toKv(request), Set.of("name"), null));
  }
}
