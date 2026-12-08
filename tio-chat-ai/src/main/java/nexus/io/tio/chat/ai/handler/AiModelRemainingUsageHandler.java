package nexus.io.tio.chat.ai.handler;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.common.context.LoginContext;
import nexus.io.tio.chat.ai.service.AiGenerateService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** GET /api/ai/model/get-remaining-usage */
public class AiModelRemainingUsageHandler {
  public HttpResponse handle(HttpRequest request) {
    return ChatResp.ok(Aop.get(AiGenerateService.class).remainingUsage(LoginContext.uid(), ParameterValidationUtils.requiredLong(request, "id")));
  }
}
