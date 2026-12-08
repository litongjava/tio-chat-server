package nexus.io.tio.chat.im.handler.feed;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.im.service.feed.FeedService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** GET /api/im/feed/comment/count */
public class FeedCommentCountHandler {
  public HttpResponse handle(HttpRequest request) {
    Long feedId = ParameterValidationUtils.requiredLong(request, "feedId");
    FeedService feedService = Aop.get(FeedService.class);
    return ChatResp.ok(feedService.commentCount(feedId));
  }
}
