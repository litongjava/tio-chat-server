package nexus.io.tio.chat.ai;

import nexus.io.tio.boot.TioApplication;
import nexus.io.tio.chat.common.boot.ChatBootConfig;

/**
 * 单独运行 luohuo-ai-server，默认端口 18877，启动后注册到 Nacos
 */
public class AiServerApp {
  public static void main(String[] args) {
    TioApplication.run(new ChatBootConfig(), new AiModule(), args);
  }
}
