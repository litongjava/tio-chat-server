package nexus.io.tio.chat.gateway.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.jfinal.kit.Kv;

import nexus.io.tio.cloud.gateway.TioBootGateway;
import nexus.io.tio.cloud.gateway.route.OnlineRoutes;
import nexus.io.tio.cloud.gateway.route.Route;
import nexus.io.tio.utils.environment.EnvUtils;

/**
 * 查询在线服务：注册中心中有实例、并且配置了路由的服务及其路径前缀
 */
public class OnlineServiceQuery {

  public Map<String, String> prefixes() {
    Map<String, String> result = new LinkedHashMap<>();
    for (Route route : OnlineRoutes.find(TioBootGateway.getRouteLocator())) {
      result.put(route.getServiceId(), OnlineRoutes.prefix(route));
    }
    result.put(EnvUtils.get("app.name"), "gateway");
    return result;
  }

  public List<Kv> options() {
    List<Kv> result = new ArrayList<>();
    for (Route route : OnlineRoutes.find(TioBootGateway.getRouteLocator())) {
      result.add(Kv.by("value", OnlineRoutes.prefix(route)).set("text", route.getServiceId()).set("label", route.getServiceId()));
    }
    return result;
  }
}
