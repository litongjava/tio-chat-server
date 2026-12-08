package nexus.io.tio.chat.im.handler.feed;

import com.jfinal.kit.Kv;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.common.context.LoginContext;
import nexus.io.tio.chat.im.service.feed.FeedService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** POST /api/im/feed/list */
public class FeedListHandler {
  public HttpResponse handle(HttpRequest request) {
    Kv body = ParameterValidationUtils.bodyKv(request);
    int pageSize = body.getInt("pageSize") == null ? 10 : body.getInt("pageSize");
    FeedService feedService = Aop.get(FeedService.class);
    return ChatResp.ok(feedService.page(LoginContext.uid(), body.getStr("cursor"), pageSize, body.getStr("userName")));
  }
}
