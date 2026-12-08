package nexus.io.tio.chat.im;

import nexus.io.tio.boot.TioApplication;
import nexus.io.tio.chat.common.boot.ChatBootConfig;

/**
 * 单独运行 luohuo-im-server，默认端口 18778，启动后注册到 Nacos
 */
public class ImServerApp {
  public static void main(String[] args) {
    TioApplication.run(new ChatBootConfig(), new ImModule(), args);
  }
}
