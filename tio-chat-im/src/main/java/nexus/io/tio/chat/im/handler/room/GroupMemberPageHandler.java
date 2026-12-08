package nexus.io.tio.chat.im.handler.room;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.im.service.group.GroupService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** GET /api/im/room/group/member/page */
public class GroupMemberPageHandler {
  public HttpResponse handle(HttpRequest request) {
    Long roomId = ParameterValidationUtils.requiredLong(request, "roomId");
    int pageNo = ParameterValidationUtils.optionalInt(request, "pageNo", 1);
    int pageSize = ParameterValidationUtils.optionalInt(request, "pageSize", 10);
    GroupService groupService = Aop.get(GroupService.class);
    return ChatResp.ok(groupService.memberPage(roomId, pageNo, pageSize));
  }
}
