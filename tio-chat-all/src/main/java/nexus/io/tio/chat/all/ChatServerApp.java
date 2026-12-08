package nexus.io.tio.chat.all;

import nexus.io.tio.boot.TioApplication;

/**
 * 所有模块打包成一个服务运行，默认端口 18760
 */
public class ChatServerApp {
  public static void main(String[] args) {
    TioApplication.run(new ChatServerConfig(), ChatModules.all(), args);
  }
}
