package nexus.io.tio.chat.common.service;

import java.time.Duration;

import com.jfinal.kit.Kv;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.boot.extension.storage.QiniuStorage;
import nexus.io.tio.boot.extension.storage.S3Storage;
import nexus.io.tio.chat.common.utils.ChatErrors;

/** 存储配置来自业务参数表，直传响应沿用客户端协议。 */
public class StorageService {
  private static final Duration EXPIRES = Duration.ofHours(1);

  public Kv token(String scene, String fileName) {
    SysConfigService config = Aop.get(SysConfigService.class);
    String engine = config.get("storageDefault");
    if (engine == null || engine.isBlank() || "qiniu".equals(engine)) {
      String bucket = config.get("qnStorageName");
      String token = QiniuStorage.uploadToken(config.get("qnAccessKey"), config.get("qnSecretKey"), bucket, EXPIRES);
      return Kv.by("domain", config.get("qnUploadUrl", "")).set("token", token).set("storagePrefix", bucket);
    }
    ChatErrors.require("minio".equals(engine), "不支持的存储引擎: " + engine);
    String key = objectKey(scene, fileName);
    try (S3Storage storage = minio(config)) {
      return Kv.by("uploadUrl", storage.presignPut(key, EXPIRES)).set("downloadUrl", storage.publicUrl(key)).set("objectKey", key);
    }
  }

  public String upload(String scene, String fileName, byte[] data) {
    SysConfigService config = Aop.get(SysConfigService.class);
    ChatErrors.require("minio".equals(config.get("storageDefault")), "当前存储引擎不支持服务端上传，请配置 MinIO");
    String key = objectKey(scene, fileName);
    try (S3Storage storage = minio(config)) {
      storage.upload(key, data, null);
      return storage.publicUrl(key);
    }
  }

  static String objectKey(String scene, String fileName) {
    String prefix = scene == null || scene.isBlank() ? "chat" : scene;
    for (String part : prefix.split("/", -1)) {
      ChatErrors.require(!part.isBlank() && !part.equals(".") && !part.equals("..") && !part.contains("\\"), "无效的存储路径");
    }
    String name = fileName == null || fileName.isBlank() ? "file" : fileName.replace('/', '_').replace('\\', '_');
    return prefix + "/" + System.currentTimeMillis() + "_" + name;
  }

  private S3Storage minio(SysConfigService config) {
    return new S3Storage(config.get("minioEndpoint"), "us-east-1", config.get("minioAccessKey"),
        config.get("minioSecretKey"), config.get("minioBucket"), config.get("minioUrlPrefix"));
  }
}
