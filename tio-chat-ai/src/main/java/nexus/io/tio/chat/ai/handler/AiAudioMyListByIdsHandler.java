package nexus.io.tio.chat.ai.handler;

import java.util.List;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.ai.service.AiCrudService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.Values;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** GET /api/ai/audio/my-list-by-ids */
public class AiAudioMyListByIdsHandler {
  public HttpResponse handle(HttpRequest request) {
    AiCrudService crud = Aop.get(AiCrudService.class);
    List<Long> ids = Values.toLongList(List.of(request.getParam("ids", "").split(",")));
    return ChatResp.ok(crud.listByIds("ai_audio", ids, crud.uid()));
  }
}
