package nexus.io.tio.chat.im.handler.feed;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.common.context.LoginContext;
import nexus.io.tio.chat.im.service.feed.FeedService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** GET /api/im/feed/latestByUser */
public class FeedLatestByUserHandler {
  public HttpResponse handle(HttpRequest request) {
    Long uid = ParameterValidationUtils.requiredLong(request, "uid");
    FeedService feedService = Aop.get(FeedService.class);
    return ChatResp.ok(feedService.latestByUser(uid, LoginContext.uid()));
  }
}
