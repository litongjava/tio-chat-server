package nexus.io.tio.chat.im.handler.room;

import java.util.List;

import com.jfinal.kit.Kv;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.common.context.LoginContext;
import nexus.io.tio.chat.im.service.group.AnnouncementService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.chat.common.utils.Values;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** POST /api/im/room/announcement/push */
public class AnnouncementPushHandler {
  public HttpResponse handle(HttpRequest request) {
    Kv body = ParameterValidationUtils.bodyKv(request);
    ParameterValidationUtils.notBlank(body.getStr("content"), "公告内容不能为空");
    AnnouncementService service = Aop.get(AnnouncementService.class);
    List<String> imageUrls = AnnouncementService.imageUrls(body.get("imageUrls"));
    return ChatResp.ok(service.push(LoginContext.uid(), Values.toLong(body.get("roomId")), body.getStr("content"),
        Values.toBool(body.get("top")), imageUrls));
  }
}
