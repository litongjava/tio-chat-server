package nexus.io.tio.chat.system.handler;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.common.service.StorageService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** GET /api/system/anyTenant/ossToken */
public class OssTokenHandler {
  public HttpResponse handle(HttpRequest request) {
    StorageService service = Aop.get(StorageService.class);
    return ChatResp.ok(service.token(request.getParam("scene", "chat"), request.getParam("fileName")));
  }
}
