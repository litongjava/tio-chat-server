package nexus.io.tio.chat.common.utils;

import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;
import java.util.List;

import nexus.io.tio.utils.network.PublicHttpUrls;

/**
 * 校验由用户提交、服务端去下载的地址：只允许 http 和 https，并且不能指向本机和内网
 */
public final class PublicUrls {

  private PublicUrls() {
  }

  public static void require(String url) {
    URI uri;
    try {
      uri = URI.create(url);
    } catch (IllegalArgumentException | NullPointerException e) {
      throw ChatErrors.of("地址格式不正确");
    }
    ChatErrors.require(PublicHttpUrls.isHttp(uri), "只支持 http 和 https 地址");
    try {
      resolve(uri.getHost());
    } catch (UnknownHostException e) {
      throw ChatErrors.of("无法解析地址：" + uri.getHost());
    }
  }

  static List<InetAddress> resolve(String host) throws UnknownHostException {
    try {
      return PublicHttpUrls.resolve(host);
    } catch (IllegalArgumentException e) {
      throw ChatErrors.of("不允许访问内网地址");
    }
  }

  public static void requirePublic(List<InetAddress> addresses) {
    try {
      PublicHttpUrls.requirePublic(addresses);
    } catch (IllegalArgumentException e) {
      throw ChatErrors.of("不允许访问内网地址");
    }
  }
}
