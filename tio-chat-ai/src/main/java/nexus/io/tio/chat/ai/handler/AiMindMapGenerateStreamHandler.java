package nexus.io.tio.chat.ai.handler;

import com.jfinal.kit.Kv;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.boot.http.TioRequestContext;
import nexus.io.tio.chat.common.context.LoginContext;
import nexus.io.tio.chat.ai.service.AiChatService;
import nexus.io.tio.chat.ai.service.AiGenerateService;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.chat.common.utils.SseUtils;
import nexus.io.tio.core.ChannelContext;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;
import nexus.io.tio.utils.thread.TioThreadUtils;

/** POST /api/ai/mind-map/generate-stream */
public class AiMindMapGenerateStreamHandler {
  public HttpResponse handle(HttpRequest request) {
    Kv body = ParameterValidationUtils.bodyKv(request);
    long uid = LoginContext.uid();
    ChannelContext ctx = SseUtils.open(request);
    TioThreadUtils.execute(() -> {
      try {
        Aop.get(AiGenerateService.class).mindMapStream(ctx, uid, body);
      } catch (Exception e) {
        AiChatService.error(ctx, e.getMessage());
      }
    });
    return TioRequestContext.getResponse();
  }
}
