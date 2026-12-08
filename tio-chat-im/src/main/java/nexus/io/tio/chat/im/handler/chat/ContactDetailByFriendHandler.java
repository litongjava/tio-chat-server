package nexus.io.tio.chat.im.handler.chat;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.common.context.LoginContext;
import nexus.io.tio.chat.im.service.chat.ContactQueryService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** GET /api/im/chat/contact/detail/friend */
public class ContactDetailByFriendHandler {
  public HttpResponse handle(HttpRequest request) {
    Long id = ParameterValidationUtils.requiredLong(request, "id");
    int roomType = ParameterValidationUtils.optionalInt(request, "roomType", 2);
    ContactQueryService service = Aop.get(ContactQueryService.class);
    return ChatResp.ok(service.detailByFriend(LoginContext.uid(), id, roomType));
  }
}
