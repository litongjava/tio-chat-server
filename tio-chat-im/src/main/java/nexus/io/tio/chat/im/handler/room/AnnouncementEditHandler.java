package nexus.io.tio.chat.im.handler.room;

import java.util.List;

import com.jfinal.kit.Kv;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.common.consts.ChatCode;
import nexus.io.tio.chat.common.context.LoginContext;
import nexus.io.tio.chat.im.service.group.AnnouncementService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.chat.common.utils.Values;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** POST /api/im/room/announcement/edit */
public class AnnouncementEditHandler {
  public HttpResponse handle(HttpRequest request) {
    Kv body = ParameterValidationUtils.bodyKv(request);
    AnnouncementService service = Aop.get(AnnouncementService.class);
    List<String> imageUrls = AnnouncementService.imageUrls(body.get("imageUrls"));
    boolean ok = service.edit(LoginContext.uid(), Values.toLong(body.get("id")), Values.toLong(body.get("roomId")),
        body.getStr("content"), Values.toBool(body.get("top")), imageUrls);
    return ok ? ChatResp.ok(true) : ChatResp.fail(ChatCode.OPERATION_EX, "编辑失败");
  }
}
