package nexus.io.tio.chat.im.handler.room;

import com.jfinal.kit.Kv;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.common.context.LoginContext;
import nexus.io.tio.chat.im.service.group.GroupMuteService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.chat.common.utils.Values;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** POST /api/im/room/group/mute */
public class GroupMuteHandler {
  public HttpResponse handle(HttpRequest request) {
    Kv body = ParameterValidationUtils.bodyKv(request);
    Long roomId = Values.toLong(body.get("roomId"));
    Long uid = Values.toLong(body.get("uid"));
    ParameterValidationUtils.required(roomId, "房间号不能为空");
    ParameterValidationUtils.required(uid, "uid不能为空");
    return ChatResp.ok(Aop.get(GroupMuteService.class).mute(LoginContext.uid(), roomId, uid, Values.toLong(body.get("duration"))));
  }
}
