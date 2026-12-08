package nexus.io.tio.chat.oauth.handler;

import nexus.io.tio.chat.common.context.LoginContext;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** POST /api/oauth/check */
public class CheckTokenHandler {
  public HttpResponse handle(HttpRequest request) {
    LoginContext.required();
    return ChatResp.ok(true);
  }
}
