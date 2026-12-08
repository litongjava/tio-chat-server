package nexus.io.tio.chat.ai.handler;

import com.jfinal.kit.Kv;

import nexus.io.db.activerecord.Db;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.chat.common.utils.Values;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** PUT /api/ai/knowledge/document/update-status */
public class AiKnowledgeDocumentStatusHandler {
  public HttpResponse handle(HttpRequest request) {
    Kv body = ParameterValidationUtils.bodyKv(request);
    return ChatResp.ok(Db.update("update ai_knowledge_document set status=? where id=?", Values.toInt(body.get("status")), Values.toLong(body.get("id"))) > 0);
  }
}
