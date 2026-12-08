package nexus.io.tio.chat.system;

import nexus.io.tio.boot.TioApplication;
import nexus.io.tio.chat.common.boot.ChatBootConfig;

/**
 * 单独运行 luohuo-system-server，默认端口 19877，启动后注册到 Nacos
 */
public class SystemServerApp {
  public static void main(String[] args) {
    TioApplication.run(new ChatBootConfig(), new SystemModule(), args);
  }
}
