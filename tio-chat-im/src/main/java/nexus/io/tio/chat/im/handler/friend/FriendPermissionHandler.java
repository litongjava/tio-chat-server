package nexus.io.tio.chat.im.handler.friend;

import com.jfinal.kit.Kv;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.common.context.LoginContext;
import nexus.io.tio.chat.im.service.FriendService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.chat.common.utils.Values;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** POST /api/im/user/friend/permissionSettings */
public class FriendPermissionHandler {
  public HttpResponse handle(HttpRequest request) {
    Kv body = ParameterValidationUtils.bodyKv(request);
    FriendService friendService = Aop.get(FriendService.class);
    return ChatResp.ok(friendService.permissionSettings(LoginContext.uid(), Values.toLong(body.get("friendId")),
        Values.toBool(body.get("hideMyPosts")), Values.toBool(body.get("hideTheirPosts"))));
  }
}
