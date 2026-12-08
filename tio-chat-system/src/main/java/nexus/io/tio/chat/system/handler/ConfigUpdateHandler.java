package nexus.io.tio.chat.system.handler;

import com.jfinal.kit.Kv;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.common.context.LoginContext;
import nexus.io.tio.chat.system.service.SystemService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** PUT /api/system/anyTenant/config/update */
public class ConfigUpdateHandler {
  public HttpResponse handle(HttpRequest request) {
    LoginContext.required();
    Kv body = ParameterValidationUtils.bodyKv(request);
    SystemService service = Aop.get(SystemService.class);
    return ChatResp.ok(service.updateConfig(body));
  }
}
