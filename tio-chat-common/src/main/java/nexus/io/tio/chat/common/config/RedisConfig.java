package nexus.io.tio.chat.common.config;

public class RedisConfig {
  public void config() {
    nexus.io.tio.boot.extension.redis.RedisConfig.start();
  }
}
