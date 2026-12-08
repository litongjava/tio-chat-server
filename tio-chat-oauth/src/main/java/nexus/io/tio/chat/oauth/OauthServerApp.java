package nexus.io.tio.chat.oauth;

import nexus.io.tio.boot.TioApplication;
import nexus.io.tio.chat.common.boot.ChatBootConfig;

/**
 * 单独运行 luohuo-oauth-server，默认端口 18773，启动后注册到 Nacos
 */
public class OauthServerApp {
  public static void main(String[] args) {
    TioApplication.run(new ChatBootConfig(), new OauthModule(), args);
  }
}
