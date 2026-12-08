package nexus.io.tio.chat.base.handler;

import java.util.List;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.base.service.BaseExtService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.Values;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;
import nexus.io.tio.utils.json.JsonUtils;

/** DELETE /api/base/anyone/extendNotice/deleteMyNotice */
public class DeleteMyNoticeHandler {
  public HttpResponse handle(HttpRequest request) {
    List<Long> ids = request.getBodyString() == null || request.getBodyString().isBlank() ? List.of() : Values.toLongList(JsonUtils.parseArray(request.getBodyString(), Object.class));
    return ChatResp.ok(Aop.get(BaseExtService.class).deleteNotice(ids));
  }
}
