package nexus.io.tio.chat.common.service;

import static org.junit.Assert.*;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import com.jfinal.kit.Kv;

import nexus.io.db.activerecord.Db;
import nexus.io.hook.HookCan;
import nexus.io.model.exception.BusinessException;
import nexus.io.tio.boot.extension.db.DbConfig;
import nexus.io.tio.utils.environment.EnvUtils;

public class StorageServiceTest {
  private final StorageService service = new StorageService();

  @Before public void init() {
    EnvUtils.set("test.storage.url", "jdbc:sqlite::memory:");
    DbConfig.start("main", "test.storage.", 1);
    Db.update("create table base_config (config_key text, config_value text, is_del integer default 0)");
  }

  @After public void stop() {
    HookCan.me().stop();
  }

  private void config(String key, String value) {
    Db.update("insert into base_config (config_key, config_value) values (?,?)", key, value);
  }

  @Test public void qiniuDefaultsToFormUpload() {
    config("qnStorageName", "images");
    config("qnUploadUrl", "https://cdn.example.org");
    config("qnAccessKey", "test-ak");
    config("qnSecretKey", "test-sk");
    Kv token = service.token(null, null);
    assertEquals("images", token.getStr("storagePrefix"));
    assertEquals("https://cdn.example.org", token.getStr("domain"));
    assertTrue(token.getStr("token").startsWith("test-ak:"));
    assertFalse(token.containsKey("uploadUrl"));
    assertThrows(BusinessException.class, () -> service.upload(null, null, new byte[0]));
  }

  @Test public void minioKeepsTheClientContract() {
    config("storageDefault", "minio");
    config("minioEndpoint", "http://127.0.0.1:9000");
    config("minioAccessKey", "test-ak");
    config("minioSecretKey", "test-sk");
    config("minioBucket", "images");
    config("minioUrlPrefix", "https://cdn.example.org");
    Kv result = service.token("chat/images", "a/b c#.jpg");
    assertTrue(result.getStr("objectKey").matches("chat/images/[0-9]+_a_b c#.jpg"));
    assertTrue(result.getStr("uploadUrl").contains("X-Amz-Expires=3600"));
    assertTrue(result.getStr("downloadUrl").endsWith("_a_b%20c%23.jpg"));
    assertThrows(BusinessException.class, () -> service.token("chat/../private", "a"));
  }
}
