package nexus.io.tio.chat.oauth.handler.ext;

import nexus.io.tio.chat.common.facade.Facades;
import nexus.io.tio.chat.common.context.LoginContext;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** GET /api/oauth/anyone/getRoleList */
public class GetRoleListHandler {
  public HttpResponse handle(HttpRequest request) {
    return ChatResp.ok(Facades.base().employeeRoleCodes(LoginContext.uid()));
  }
}
