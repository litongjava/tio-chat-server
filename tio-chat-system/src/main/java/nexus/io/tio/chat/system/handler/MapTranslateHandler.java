package nexus.io.tio.chat.system.handler;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.system.service.MapService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** GET /api/system/anyTenant/map/coord/translate */
public class MapTranslateHandler {
  public HttpResponse handle(HttpRequest request) {
    double lat = Double.parseDouble(request.getParam("lat"));
    double lng = Double.parseDouble(request.getParam("lng"));
    return ChatResp.ok(Aop.get(MapService.class).translate(lat, lng));
  }
}
