package nexus.io.tio.chat.im.handler.room;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.common.context.LoginContext;
import nexus.io.tio.chat.im.service.group.GroupService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** GET /api/im/room/group/list */
public class GroupListHandler {
  public HttpResponse handle(HttpRequest request) {
    GroupService groupService = Aop.get(GroupService.class);
    return ChatResp.ok(groupService.groupList(LoginContext.uid()));
  }
}
