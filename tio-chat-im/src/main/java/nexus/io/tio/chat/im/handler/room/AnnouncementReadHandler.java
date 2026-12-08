package nexus.io.tio.chat.im.handler.room;

import com.jfinal.kit.Kv;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.common.context.LoginContext;
import nexus.io.tio.chat.im.service.group.AnnouncementService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.chat.common.utils.Values;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** POST /api/im/room/announcement/read */
public class AnnouncementReadHandler {
  public HttpResponse handle(HttpRequest request) {
    Kv body = ParameterValidationUtils.bodyKv(request);
    AnnouncementService service = Aop.get(AnnouncementService.class);
    return ChatResp.ok(service.read(LoginContext.uid(), Values.toLong(body.get("roomId")), Values.toLong(body.get("announcementId"))));
  }
}
