package nexus.io.tio.chat.generator.service;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.jfinal.kit.Kv;

import lombok.extern.slf4j.Slf4j;
import nexus.io.tio.boot.generator.GeneratedFile;
import nexus.io.tio.boot.generator.TemplateRenderer;
import nexus.io.tio.chat.generator.model.GenerateReq;
import nexus.io.tio.chat.common.utils.ChatErrors;
import nexus.io.tio.utils.environment.EnvUtils;

/**
 * 按表配置渲染模板：预览、打包下载、写到本地目录
 */
@Slf4j
public class GenCodeService {
  private static final TemplateRenderer RENDERER = new TemplateRenderer(GenCodeService.class, "/", (template, code) ->
      template.contains("/web/") && (template.contains(".ts.") || template.contains(".tsx.")) ? removeUnusedImports(code) : code);
  private static final Pattern SINGLE_IMPORT = Pattern.compile("\\s*import \\{ (\\w+) \\} from '[^']+';?\\s*");
  private static final Pattern COMMENT = Pattern.compile("^\\s*//.*$", Pattern.MULTILINE);

  public static Map<String, String> fieldTemplates() {
    return GenTemplates.fieldTemplates();
  }

  public static Map<String, String> defaultStrategies() {
    return GenTemplates.defaultStrategies();
  }

  /** 预览：模板路径 -> 代码；从表的模板带 sub- 前缀，单个模板出错时显示错误信息 */
  public Map<String, String> preview(Long id, String template) {
    Kv table = GenModel.loadTable(id);
    Map<String, String> result = new LinkedHashMap<>();
    Map<String, Object> subModel = null;
    Map<String, String> subResult = new LinkedHashMap<>();
    if (GenEnums.TPL_MAIN_SUB.equals(table.getStr("tplType"))) {
      Kv subTable = GenModel.loadTable(table.getLong("subId"));
      subModel = GenModel.build(subTable, null);
      previewAll(subModel, GenTemplates.subList(template, subModel), template, subResult);
    }
    Map<String, Object> model = GenModel.build(table, subModel);
    previewAll(model, GenTemplates.list(template, model), template, result);
    subResult.forEach((key, value) -> result.put("sub-" + key, value));
    return result;
  }

  @SuppressWarnings("unchecked")
  private void previewAll(Map<String, Object> model, List<String> templates, String templateType, Map<String, String> result) {
    result.putAll(RENDERER.preview(templates, model));
    if (GenTemplates.BACKEND.equals(templateType)) {
      for (Kv enumType : (List<Kv>) model.get("enumList")) {
        model.put("enumType", enumType);
        String key = "/templates/java/" + enumType.getStr("enumName") + ".java.ftl";
        result.put(key, RENDERER.preview(GenTemplates.ENUM, model));
      }
    }
  }

  /** 模板按字段类型导入工具，实际生成的代码不一定用到，只处理一行导入一个名称的情况 */
  static String removeUnusedImports(String code) {
    String[] lines = code.split("\n", -1);
    String body = COMMENT.matcher(code).replaceAll("");
    StringBuilder result = new StringBuilder();
    for (int i = 0; i < lines.length; i++) {
      Matcher matcher = SINGLE_IMPORT.matcher(lines[i]);
      boolean unused = false;
      if (matcher.matches()) {
        String name = matcher.group(1);
        Matcher uses = Pattern.compile("\\b" + Pattern.quote(name) + "\\b").matcher(body);
        int count = 0;
        while (uses.find()) {
          count++;
        }
        unused = count < 2;
      }
      if (!unused) {
        result.append(lines[i]);
        if (i < lines.length - 1) {
          result.append('\n');
        }
      }
    }
    return result.toString();
  }

  /** 一张表（含从表）要生成的全部文件。任何一个模板出错都中止，不留下只生成了一半的代码 */
  private List<GeneratedFile> files(Long id, String templateType) {
    Kv table = GenModel.loadTable(id);
    List<GeneratedFile> files = new ArrayList<>();
    Map<String, Object> subModel = null;
    Kv subTable = null;
    if (GenEnums.TPL_MAIN_SUB.equals(table.getStr("tplType"))) {
      subTable = GenModel.loadTable(table.getLong("subId"));
      subModel = GenModel.build(subTable, null);
      addFiles(files, subModel, GenTemplates.subList(templateType, subModel), templateType, subTable, null);
    }
    Map<String, Object> model = GenModel.build(table, subModel);
    addFiles(files, model, GenTemplates.list(templateType, model), templateType, table, subTable);
    return files;
  }

  @SuppressWarnings("unchecked")
  private void addFiles(List<GeneratedFile> files, Map<String, Object> model, List<String> templates, String templateType, Kv table,
      Kv subTable) {
    try {
      for (String template : templates) {
        String path = GenTemplates.outputFile(templateType, template, table, subTable, null);
        files.add(RENDERER.file(template, safePath(path), model));
      }
      if (GenTemplates.BACKEND.equals(templateType)) {
        for (Kv enumType : (List<Kv>) model.get("enumList")) {
          model.put("enumType", enumType);
          String path = GenTemplates.outputFile(templateType, GenTemplates.ENUM, table, null, enumType.getStr("enumName"));
          files.add(RENDERER.file(GenTemplates.ENUM, safePath(path), model));
        }
      }
    } catch (IOException e) {
      log.error("generate {} failed", table.getStr("name"), e);
      throw ChatErrors.of("代码生成异常，请检查【" + table.getStr("name") + "】的配置：" + e.getMessage());
    }
  }

  /** 路径来自表配置，不允许跳出输出目录，也不允许让压缩包解压到目录之外 */
  static String safePath(String path) {
    try {
      return GeneratedFile.safePath(path);
    } catch (IllegalArgumentException e) {
      throw ChatErrors.of("生成路径不合法：" + path);
    }
  }

  /** @return 压缩包内容 */
  public byte[] zip(List<Long> ids, String template) {
    ChatErrors.require(ids != null && !ids.isEmpty(), "请选择需生成表");
    List<GeneratedFile> files = new ArrayList<>();
    for (Long id : ids) {
      files.addAll(files(id, template));
    }
    try {
      return GeneratedFile.zip(files);
    } catch (IOException e) {
      throw ChatErrors.of("打包失败：" + e.getMessage());
    }
  }

  /** 写到服务器本地目录，只有开发环境可以使用，线上请使用打包下载 */
  public boolean generate(GenerateReq req) {
    requireDev();
    ChatErrors.require(req.getIds() != null && !req.getIds().isEmpty(), "请选择需生成表");
    ChatErrors.require(req.getTemplate() != null, "请选择需生成类型");
    Map<String, String> overrides = req.getFileOverrideConfig() == null ? Map.of() : req.getFileOverrideConfig();
    for (Long id : req.getIds()) {
      Kv table = GenModel.loadTable(id);
      String dir = GenTemplates.outputDir(req.getTemplate(), table);
      ChatErrors.require(dir != null && !dir.isEmpty(), "请先配置代码生成的绝对路径");
      for (GeneratedFile file : files(id, req.getTemplate())) {
        write(dir, file, overrides.getOrDefault(file.template(), GenTemplates.strategy(file.template())));
      }
    }
    return true;
  }

  static void requireDev() {
    ChatErrors.require(EnvUtils.isDev(), "只有本地环境（app.env=dev）能直接生成代码到指定路径，线上部署的程序请使用打包下载");
  }

  private void write(String dir, GeneratedFile file, String strategy) {
    GeneratedFile.Policy policy = switch (String.valueOf(strategy)) {
    case GenTemplates.IGNORE -> GeneratedFile.Policy.IGNORE;
    case GenTemplates.EXIST_IGNORE -> GeneratedFile.Policy.EXIST_IGNORE;
    case GenTemplates.ADD -> GeneratedFile.Policy.ADD;
    default -> GeneratedFile.Policy.OVERRIDE;
    };
    try {
      file.write(Path.of(dir), policy);
    } catch (IOException e) {
      throw ChatErrors.of("写入文件失败：" + Path.of(dir).resolve(file.path()) + " " + e.getMessage());
    }
  }
}
