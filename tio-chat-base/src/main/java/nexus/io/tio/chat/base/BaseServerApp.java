package nexus.io.tio.chat.base;

import nexus.io.tio.boot.TioApplication;
import nexus.io.tio.chat.common.boot.ChatBootConfig;

/**
 * 单独运行 luohuo-base-server，默认端口 18764，启动后注册到 Nacos
 */
public class BaseServerApp {
  public static void main(String[] args) {
    TioApplication.run(new ChatBootConfig(), new BaseModule(), args);
  }
}
