package nexus.io.tio.chat.im.handler.misc;

import com.jfinal.kit.Kv;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.im.service.SensitiveWordService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** POST /api/im/sensitiveWord/check */
public class SensitiveWordCheckHandler {
  public HttpResponse handle(HttpRequest request) {
    String text = request.getParam("text");
    ParameterValidationUtils.notBlank(text, "text不能为空");
    SensitiveWordService service = Aop.get(SensitiveWordService.class);
    return ChatResp.ok(Kv.by("hit", service.hasSensitiveWord(text)).set("filtered", service.filter(text)));
  }
}
