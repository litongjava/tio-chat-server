package nexus.io.tio.chat.generator.service;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import nexus.io.tio.boot.generator.GeneratedFile;
import nexus.io.tio.boot.generator.ProjectGenerator;
import nexus.io.tio.chat.generator.model.ProjectGenerateReq;
import nexus.io.tio.chat.common.utils.ChatErrors;
import nexus.io.tio.utils.environment.EnvUtils;

/**
 * 生成一个可以直接运行的 tio-boot 服务项目；类型 CLOUD 的项目启动后注册到 Nacos
 */
public class GenProjectService {
  private static final ProjectGenerator GENERATOR = new ProjectGenerator();

  public ProjectGenerateReq getDef() {
    ProjectGenerateReq def = new ProjectGenerateReq();
    def.setAuthor(GenConfig.author());
    def.setType("CLOUD");
    def.setOutputDir(GenConfig.outputDir());
    def.setProjectPrefix(GenConfig.projectPrefix());
    def.setParent(GenConfig.parent());
    def.setGroupId(GenConfig.parent());
    def.setUtilParent("nexus.io");
    def.setUtilGroupId("nexus.io");
    def.setVersion("1.0.0");
    def.setServerPort(8080);
    def.setSeata(false);
    return def;
  }

  public boolean generate(ProjectGenerateReq req) {
    GenCodeService.requireDev();
    ChatErrors.require(req.getOutputDir() != null && !req.getOutputDir().isEmpty(), "请填写输出路径");
    try {
      for (GeneratedFile file : files(req)) {
        file.write(Path.of(req.getOutputDir()), GeneratedFile.Policy.OVERRIDE);
      }
    } catch (IOException e) {
      throw ChatErrors.of("写入项目失败：" + e.getMessage());
    }
    return true;
  }

  public byte[] download(ProjectGenerateReq req) {
    try {
      return GeneratedFile.zip(files(req));
    } catch (IOException e) {
      throw ChatErrors.of("打包失败：" + e.getMessage());
    }
  }

  private List<GeneratedFile> files(ProjectGenerateReq req) {
    require(req.getAuthor(), "请填写作者");
    require(req.getProjectPrefix(), "请填写项目前缀");
    require(req.getServiceName(), "请填写服务名");
    require(req.getModuleName(), "请填写模块名");
    require(req.getParent(), "请填写基础包");
    require(req.getGroupId(), "请填写服务groupId");
    require(req.getVersion(), "请填写版本号");
    require(req.getDescription(), "请填写服务中文名");
    ChatErrors.require(req.getServerPort() != null, "请填写端口号");
    ChatErrors.require(req.getServiceName().matches("[a-zA-Z][a-zA-Z0-9_-]*"), "服务名只能包含字母、数字、下划线和中划线");
    ChatErrors.require(req.getModuleName().matches("[a-z][a-z0-9_]*"), "模块名只能包含小写字母、数字和下划线");
    ChatErrors.require(req.getParent().matches("[a-z][a-z0-9_]*(\\.[a-z][a-z0-9_]*)*"), "基础包不合法");

    ProjectGenerator.Options options = new ProjectGenerator.Options();
    options.projectPrefix = req.getProjectPrefix();
    options.serviceName = req.getServiceName();
    options.moduleName = req.getModuleName();
    options.parent = req.getParent();
    options.groupId = req.getGroupId();
    options.version = req.getVersion();
    options.description = req.getDescription();
    options.author = req.getAuthor();
    options.cloud = !"BOOT".equals(req.getType());
    options.serverPort = req.getServerPort();
    options.applicationName = req.getApplicationName();
    options.seata = Boolean.TRUE.equals(req.getSeata());
    // 未显式指定的框架版本由 nexus-bom:1.0.0 管理（java-db 1.6.3）。
    for (String key : List.of("tio-boot", "tio-cloud", "java-db", "jedis", "seata", "jfinal-aop", "tio-boot-db", "tio-boot-redis", "java-model", "tio-utils")) {
      String version = EnvUtils.get("generator." + key + "-version");
      if (version != null && !version.isBlank()) {
        String artifact = switch (key) {
        case "tio-cloud" -> "tio-cloud-nacos";
        case "seata" -> "seata-all";
        default -> key;
        };
        options.versions.put(artifact, version);
      }
    }
    try {
      return GENERATOR.files(options);
    } catch (IOException | IllegalArgumentException e) {
      throw ChatErrors.of("生成项目失败：" + e.getMessage());
    }
  }

  private void require(String value, String message) {
    ChatErrors.require(value != null && !value.isEmpty(), message);
  }

}
