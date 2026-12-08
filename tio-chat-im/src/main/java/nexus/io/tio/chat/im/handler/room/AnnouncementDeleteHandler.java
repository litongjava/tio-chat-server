package nexus.io.tio.chat.im.handler.room;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.common.context.LoginContext;
import nexus.io.tio.chat.im.service.group.AnnouncementService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.chat.common.utils.Values;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** POST /api/im/room/announcement/delete */
public class AnnouncementDeleteHandler {
  public HttpResponse handle(HttpRequest request) {
    Long id = ParameterValidationUtils.optionalLong(request, "id");
    if (id == null) {
      id = Values.toLong(ParameterValidationUtils.bodyKv(request).get("id"));
    }
    ParameterValidationUtils.required(id, "id不能为空");
    AnnouncementService service = Aop.get(AnnouncementService.class);
    return ChatResp.ok(service.delete(LoginContext.uid(), id));
  }
}
