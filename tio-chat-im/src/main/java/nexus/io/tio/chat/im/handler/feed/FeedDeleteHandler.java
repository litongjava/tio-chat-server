package nexus.io.tio.chat.im.handler.feed;

import com.jfinal.kit.Kv;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.im.service.feed.FeedService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.chat.common.utils.Values;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** POST /api/im/feed/del */
public class FeedDeleteHandler {
  public HttpResponse handle(HttpRequest request) {
    Kv body = ParameterValidationUtils.bodyKv(request);
    Long feedId = Values.toLong(body.get("feedId"));
    ParameterValidationUtils.required(feedId, "feedId不能为空");
    FeedService feedService = Aop.get(FeedService.class);
    return ChatResp.ok(feedService.delete(feedId));
  }
}
