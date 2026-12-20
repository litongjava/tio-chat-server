package nexus.io.tio.chat.common.config;

import java.util.List;

import nexus.io.tio.boot.module.GenericModule;
import nexus.io.tio.cloud.nacos.TioBootNacos;

/**
 * 启用 nacos.discovery.enabled 时，以本进程包含的模块对应的服务名注册到 Nacos：
 * 单个服务注册一个名字，所有模块一个进程时注册全部名字，网关路由不需要改动。
 */
public class CloudConfig {

  public void config(GenericModule... modules) {
    TioBootNacos.startModules(modules);
  }

  public void config(List<String> serviceNames) {
    TioBootNacos.startServices(serviceNames);
  }
}
