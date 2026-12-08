package nexus.io.tio.chat.im;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.boot.module.GenericModule;
import nexus.io.tio.chat.im.config.route.ImChatRouteConfig;
import nexus.io.tio.chat.im.config.route.ImFeedRouteConfig;
import nexus.io.tio.chat.im.config.route.ImFriendRouteConfig;
import nexus.io.tio.chat.im.config.route.ImMiscRouteConfig;
import nexus.io.tio.chat.im.config.route.ImRoomRouteConfig;
import nexus.io.tio.chat.im.config.route.ImUserRouteConfig;
import nexus.io.tio.chat.common.facade.Facades;
import nexus.io.tio.chat.common.facade.ImFacade;
import nexus.io.tio.chat.common.handler.InternalFacadeHandler;
import nexus.io.tio.chat.common.service.DelayedTaskService;
import nexus.io.tio.chat.im.service.ImFacadeLocal;
import nexus.io.tio.chat.im.service.chat.MessageService;
import nexus.io.tio.http.server.router.HttpRequestRouter;

/**
 * 好友、会话、消息、群聊、朋友圈与表情（luohuo-im-server）
 */
public class ImModule implements GenericModule {
  public static final String SERVICE_NAME = "luohuo-im-server";
  public static final int DEFAULT_PORT = 18778;

  @Override
  public String serviceName() {
    return SERVICE_NAME;
  }

  @Override
  public int defaultPort() {
    return DEFAULT_PORT;
  }

  @Override
  public void config(HttpRequestRouter router) throws Exception {
    Aop.get(DelayedTaskService.class).register(MessageService.TASK_PUSH_RETRY, Aop.get(MessageService.class)::retryIfUnacked);
    ImFacadeLocal local = new ImFacadeLocal();
    Facades.setIm(local);
    router.post(Facades.IM_PATH, new InternalFacadeHandler(ImFacade.class, local)::handle);
    new ImUserRouteConfig().config(router);
    new ImChatRouteConfig().config(router);
    new ImFriendRouteConfig().config(router);
    new ImRoomRouteConfig().config(router);
    new ImMiscRouteConfig().config(router);
    new ImFeedRouteConfig().config(router);
  }
}
