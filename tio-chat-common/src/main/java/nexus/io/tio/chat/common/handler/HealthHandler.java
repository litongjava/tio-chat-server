package nexus.io.tio.chat.common.handler;

import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** GET /health */
public class HealthHandler {
  public HttpResponse handle(HttpRequest request) {
    return ChatResp.ok("ok");
  }
}
