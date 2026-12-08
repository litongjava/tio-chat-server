package nexus.io.tio.chat.im.handler.chat;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.common.context.LoginContext;
import nexus.io.tio.chat.im.service.chat.ContactQueryService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** GET /api/im/chat/contact/detail */
public class ContactDetailHandler {
  public HttpResponse handle(HttpRequest request) {
    Long roomId = ParameterValidationUtils.requiredLong(request, "id");
    ContactQueryService service = Aop.get(ContactQueryService.class);
    return ChatResp.ok(service.detail(LoginContext.uid(), roomId));
  }
}
