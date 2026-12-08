package nexus.io.tio.chat.all;

import nexus.io.tio.chat.common.boot.ChatBootConfig;
import nexus.io.tio.utils.environment.EnvUtils;

final class ChatServerConfig extends ChatBootConfig {
  @Override
  protected void configureDefaults() {
    EnvUtils.setDefault("app.name", "tio-chat-server");
    EnvUtils.setDefault("server.port", "18760");
    EnvUtils.setDefault("nacos.discovery.enabled", "false");
  }
}
