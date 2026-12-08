package nexus.io.tio.chat.base;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.boot.module.GenericModule;
import nexus.io.tio.chat.base.config.route.BaseRouteConfig;
import nexus.io.tio.chat.common.facade.BaseFacade;
import nexus.io.tio.chat.common.facade.Facades;
import nexus.io.tio.chat.common.handler.InternalFacadeHandler;
import nexus.io.tio.chat.base.service.BaseFacadeLocal;
import nexus.io.tio.chat.base.service.msg.MsgSendService;
import nexus.io.tio.http.server.router.HttpRequestRouter;

/**
 * 后台管理：租户、用户、组织、角色资源、字典参数与日志（luohuo-base-server）
 */
public class BaseModule implements GenericModule {
  public static final String SERVICE_NAME = "luohuo-base-server";
  public static final int DEFAULT_PORT = 18764;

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
    BaseFacadeLocal local = new BaseFacadeLocal();
    Facades.setBase(local);
    router.post(Facades.BASE_PATH, new InternalFacadeHandler(BaseFacade.class, local)::handle);
    new BaseRouteConfig().config(router);
    Aop.get(MsgSendService.class).startScheduler();
  }
}
