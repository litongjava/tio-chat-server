package nexus.io.tio.chat.im.handler.misc;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.common.context.LoginContext;
import nexus.io.tio.chat.im.service.ImExtraService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** GET /api/im/user/emoji/list */
public class EmojiListHandler {
  public HttpResponse handle(HttpRequest request) {
    ImExtraService service = Aop.get(ImExtraService.class);
    return ChatResp.ok(service.emojis(LoginContext.uid()));
  }
}
