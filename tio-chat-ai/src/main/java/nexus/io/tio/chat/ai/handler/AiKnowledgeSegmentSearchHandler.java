package nexus.io.tio.chat.ai.handler;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.ai.service.AiKnowledgeService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** GET /api/ai/knowledge/segment/search */
public class AiKnowledgeSegmentSearchHandler {
  public HttpResponse handle(HttpRequest request) {
    Long knowledgeId = ParameterValidationUtils.requiredLong(request, "knowledgeId");
    Integer topK = ParameterValidationUtils.optionalLong(request, "topK") == null ? null : ParameterValidationUtils.optionalInt(request, "topK", 3);
    return ChatResp.ok(Aop.get(AiKnowledgeService.class).search(knowledgeId, request.getParam("content"), topK));
  }
}
