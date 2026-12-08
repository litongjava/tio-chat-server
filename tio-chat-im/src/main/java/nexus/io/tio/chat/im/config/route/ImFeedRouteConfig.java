package nexus.io.tio.chat.im.config.route;

import nexus.io.tio.chat.im.handler.feed.FeedCommentAddHandler;
import nexus.io.tio.chat.im.handler.feed.FeedCommentAdminDeleteHandler;
import nexus.io.tio.chat.im.handler.feed.FeedCommentAllHandler;
import nexus.io.tio.chat.im.handler.feed.FeedCommentCountHandler;
import nexus.io.tio.chat.im.handler.feed.FeedCommentDeleteHandler;
import nexus.io.tio.chat.im.handler.feed.FeedCommentListHandler;
import nexus.io.tio.chat.im.handler.feed.FeedDeleteHandler;
import nexus.io.tio.chat.im.handler.feed.FeedDetailHandler;
import nexus.io.tio.chat.im.handler.feed.FeedEditHandler;
import nexus.io.tio.chat.im.handler.feed.FeedHasLikedHandler;
import nexus.io.tio.chat.im.handler.feed.FeedLatestByUserHandler;
import nexus.io.tio.chat.im.handler.feed.FeedLikeCountHandler;
import nexus.io.tio.chat.im.handler.feed.FeedLikeListHandler;
import nexus.io.tio.chat.im.handler.feed.FeedLikeToggleHandler;
import nexus.io.tio.chat.im.handler.feed.FeedListHandler;
import nexus.io.tio.chat.im.handler.feed.FeedPermissionHandler;
import nexus.io.tio.chat.im.handler.feed.FeedPushHandler;
import nexus.io.tio.chat.im.handler.feed.TargetAddHandler;
import nexus.io.tio.chat.im.handler.feed.TargetDeleteHandler;
import nexus.io.tio.chat.im.handler.feed.TargetDetailHandler;
import nexus.io.tio.chat.im.handler.feed.TargetEditHandler;
import nexus.io.tio.chat.im.handler.feed.TargetRelDetailHandler;
import nexus.io.tio.chat.im.handler.feed.TargetRelEditHandler;
import nexus.io.tio.http.server.router.HttpRequestRouter;

public class ImFeedRouteConfig {
  private static final String P = "/api/im";

  public void config(HttpRequestRouter r) {
    r.post(P + "/feed/list", new FeedListHandler()::handle);
    r.post(P + "/feed/pushFeed", new FeedPushHandler()::handle);
    r.get(P + "/feed/getFeedPermission", new FeedPermissionHandler()::handle);
    r.post(P + "/feed/edit", new FeedEditHandler()::handle);
    r.post(P + "/feed/del", new FeedDeleteHandler()::handle);
    r.get(P + "/feed/detail", new FeedDetailHandler()::handle);
    r.get(P + "/feed/latestByUser", new FeedLatestByUserHandler()::handle);
    r.post(P + "/feed/comment/add", new FeedCommentAddHandler()::handle);
    r.post(P + "/feed/comment/del", new FeedCommentAdminDeleteHandler()::handle);
    r.post(P + "/feed/comment/delete", new FeedCommentDeleteHandler()::handle);
    r.post(P + "/feed/comment/list", new FeedCommentListHandler()::handle);
    r.get(P + "/feed/comment/count", new FeedCommentCountHandler()::handle);
    r.get(P + "/feed/comment/all", new FeedCommentAllHandler()::handle);
    r.post(P + "/feed/like/toggle", new FeedLikeToggleHandler()::handle);
    r.get(P + "/feed/like/list", new FeedLikeListHandler()::handle);
    r.get(P + "/feed/like/count", new FeedLikeCountHandler()::handle);
    r.get(P + "/feed/like/hasLiked", new FeedHasLikedHandler()::handle);
    r.post(P + "/target/add", new TargetAddHandler()::handle);
    r.post(P + "/target/edit", new TargetEditHandler()::handle);
    r.get(P + "/target/detail", new TargetDetailHandler()::handle);
    r.post(P + "/target/del", new TargetDeleteHandler()::handle);
    r.get(P + "/target/rel/detail", new TargetRelDetailHandler()::handle);
    r.post(P + "/target/rel/edit", new TargetRelEditHandler()::handle);
  }
}
