package nexus.io.tio.chat.im.config.route;

import nexus.io.tio.chat.im.handler.friend.FriendCheckHandler;
import nexus.io.tio.chat.im.handler.friend.FriendDeleteHandler;
import nexus.io.tio.chat.im.handler.friend.FriendPageHandler;
import nexus.io.tio.chat.im.handler.friend.FriendPermissionHandler;
import nexus.io.tio.chat.im.handler.friend.FriendRemarkHandler;
import nexus.io.tio.chat.im.handler.friend.FriendSearchHandler;
import nexus.io.tio.http.server.router.HttpRequestRouter;

public class ImFriendRouteConfig {
  private static final String P = "/api/im/user/friend";

  public void config(HttpRequestRouter r) {
    r.get(P + "/check", new FriendCheckHandler()::handle);
    r.get(P + "/search", new FriendSearchHandler()::handle);
    r.delete(P + "", new FriendDeleteHandler()::handle);
    r.get(P + "/page", new FriendPageHandler()::handle);
    r.post(P + "/updateRemark", new FriendRemarkHandler()::handle);
    r.post(P + "/permissionSettings", new FriendPermissionHandler()::handle);
  }
}
