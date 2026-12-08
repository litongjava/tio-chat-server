package nexus.io.tio.chat.ai.handler;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.ai.service.AiKnowledgeService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** GET /api/ai/knowledge/segment/split */
public class AiKnowledgeSegmentSplitHandler {
  public HttpResponse handle(HttpRequest request) {
    Integer maxTokens = ParameterValidationUtils.optionalInt(request, "segmentMaxTokens", 500);
    return ChatResp.ok(Aop.get(AiKnowledgeService.class).splitUrl(request.getParam("url"), maxTokens));
  }
}
