package nexus.io.tio.chat.common.boot;

import java.util.ArrayList;
import java.util.List;
import java.util.TimeZone;

import nexus.io.tio.boot.module.GenericModule;
import nexus.io.tio.boot.module.ModuleConfiguration;
import nexus.io.tio.boot.server.TioBootServer;
import nexus.io.tio.chat.common.config.ChatExceptionHandler;
import nexus.io.tio.chat.common.config.CloudConfig;
import nexus.io.tio.chat.common.config.DbConfig;
import nexus.io.tio.chat.common.config.InterceptorConfig;
import nexus.io.tio.chat.common.config.JsonConfig;
import nexus.io.tio.chat.common.config.RedisConfig;
import nexus.io.tio.chat.common.facade.Facades;
import nexus.io.tio.chat.common.handler.HealthHandler;
import nexus.io.tio.http.server.router.HttpRequestRouter;
import nexus.io.tio.utils.environment.EnvUtils;

/**
 * 公共启动配置：JSON、数据库、Redis、异常处理、登录拦截、健康检查和 Nacos 注册，
 * 然后依次配置本进程包含的模块。
 */
public class ChatBootConfig implements ModuleConfiguration {
  @Override
  public void beforeStart() {
    String timeZone = System.getProperty("app.time-zone", System.getenv().getOrDefault("APP_TIME_ZONE", "Asia/Shanghai"));
    TimeZone.setDefault(TimeZone.getTimeZone(timeZone));
    configureDefaults();
  }

  protected void configureDefaults() {
    EnvUtils.setDefault("nacos.discovery.enabled", "true");
  }

  @Override
  public void beforeModules(HttpRequestRouter router, GenericModule[] modules) throws Exception {
    List<String> serviceNames = new ArrayList<>();
    for (GenericModule module : modules) {
      serviceNames.add(module.serviceName());
    }
    new CloudConfig().config(serviceNames);
    new JsonConfig().config();
    new DbConfig().config();
    new RedisConfig().config();
    TioBootServer.me().setExceptionHandler(new ChatExceptionHandler());
    new InterceptorConfig().config();

    router.get("/health", new HealthHandler()::handle);
  }

  @Override
  public void afterModules(HttpRequestRouter router) throws Exception {
    // 本进程没有的模块，通过服务名远程调用
    Facades.useRemoteForMissing();
  }
}
