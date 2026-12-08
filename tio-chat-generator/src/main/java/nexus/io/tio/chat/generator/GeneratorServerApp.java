package nexus.io.tio.chat.generator;

import nexus.io.tio.boot.TioApplication;
import nexus.io.tio.chat.common.boot.ChatBootConfig;

/**
 * 单独运行 luohuo-generator-server，默认端口 18780，启动后注册到 Nacos
 */
public class GeneratorServerApp {
  public static void main(String[] args) {
    TioApplication.run(new ChatBootConfig(), new GeneratorModule(), args);
  }
}
