package nexus.io.tio.chat.system.handler;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.system.service.SystemService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** GET /api/system/anyTenant/storage/provider */
public class StorageProviderHandler {
  public HttpResponse handle(HttpRequest request) {
    SystemService service = Aop.get(SystemService.class);
    return ChatResp.ok(service.storageProvider());
  }
}
