package nexus.io.tio.chat.ai.handler;

import com.jfinal.kit.Kv;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.ai.service.AiGenerateService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** POST /api/ai/image/midjourney/notify */
public class AiMidjourneyNotifyHandler {
  public HttpResponse handle(HttpRequest request) {
    Kv body = ParameterValidationUtils.bodyKv(request);
    return ChatResp.ok(Aop.get(AiGenerateService.class).notifyTask("ai_image", body.getStr("id"), body.getStr("status"), body.getStr("imageUrl"), "pic_url"));
  }
}
