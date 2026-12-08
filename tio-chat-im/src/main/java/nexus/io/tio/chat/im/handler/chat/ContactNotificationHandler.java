package nexus.io.tio.chat.im.handler.chat;

import com.jfinal.kit.Kv;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.common.context.LoginContext;
import nexus.io.tio.chat.im.service.ContactService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.chat.common.utils.Values;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** POST /api/im/chat/notification */
public class ContactNotificationHandler {
  public HttpResponse handle(HttpRequest request) {
    Kv body = ParameterValidationUtils.bodyKv(request);
    ContactService contactService = Aop.get(ContactService.class);
    return ChatResp.ok(contactService.setNotification(LoginContext.uid(), Values.toLong(body.get("roomId")), Values.toInt(body.get("type"))));
  }
}
