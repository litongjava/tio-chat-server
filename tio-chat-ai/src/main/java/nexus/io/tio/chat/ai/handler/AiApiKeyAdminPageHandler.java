package nexus.io.tio.chat.ai.handler;

import java.util.Set;

import com.jfinal.kit.Kv;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.ai.service.AiCrudService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.RequestParams;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** GET /api/ai/api-key/admin/page */
public class AiApiKeyAdminPageHandler {
  public HttpResponse handle(HttpRequest request) {
    AiCrudService crud = Aop.get(AiCrudService.class);
    Kv page = crud.page("ai_api_key", RequestParams.toKv(request), Set.of("name"), null);
    crud.maskApiKeys(page.getAs("list"), crud.uid());
    return ChatResp.ok(page);
  }
}
