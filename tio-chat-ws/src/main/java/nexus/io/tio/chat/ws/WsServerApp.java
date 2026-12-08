package nexus.io.tio.chat.ws;

import nexus.io.tio.boot.TioApplication;
import nexus.io.tio.chat.common.boot.ChatBootConfig;

/**
 * 单独运行 luohuo-ws-server，默认端口 19778，启动后注册到 Nacos
 */
public class WsServerApp {
  public static void main(String[] args) {
    TioApplication.run(new ChatBootConfig(), new WsModule(), args);
  }
}
