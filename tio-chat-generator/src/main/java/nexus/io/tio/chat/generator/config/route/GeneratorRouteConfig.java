package nexus.io.tio.chat.generator.config.route;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.common.config.route.CrudRouteRegistrar;
import nexus.io.tio.chat.generator.handler.ColumnSyncFieldHandler;
import nexus.io.tio.chat.generator.handler.DownloadZipHandler;
import nexus.io.tio.chat.generator.handler.FieldTemplateHandler;
import nexus.io.tio.chat.generator.handler.FindTableListHandler;
import nexus.io.tio.chat.generator.handler.GeneratorCodeHandler;
import nexus.io.tio.chat.generator.handler.ImportCheckHandler;
import nexus.io.tio.chat.generator.handler.ImportTableHandler;
import nexus.io.tio.chat.generator.handler.OverrideStrategyHandler;
import nexus.io.tio.chat.generator.handler.PreviewCodeHandler;
import nexus.io.tio.chat.generator.handler.ProjectDefHandler;
import nexus.io.tio.chat.generator.handler.ProjectDownloadHandler;
import nexus.io.tio.chat.generator.handler.ProjectGenerateHandler;
import nexus.io.tio.chat.generator.handler.ProjectPropertiesHandler;
import nexus.io.tio.chat.generator.handler.SelectTableListHandler;
import nexus.io.tio.chat.generator.handler.SyncFieldHandler;
import nexus.io.tio.chat.generator.handler.TableCopyHandler;
import nexus.io.tio.chat.generator.handler.TableDeleteHandler;
import nexus.io.tio.chat.generator.handler.TableDetailHandler;
import nexus.io.tio.chat.generator.handler.TableGetHandler;
import nexus.io.tio.chat.generator.handler.TablePageHandler;
import nexus.io.tio.chat.generator.handler.TableQueryHandler;
import nexus.io.tio.chat.generator.handler.TableSaveHandler;
import nexus.io.tio.chat.generator.handler.TableUpdateHandler;
import nexus.io.tio.chat.generator.service.GenTableService;
import nexus.io.tio.http.server.router.HttpRequestRouter;

/**
 * 代码生成接口，只有管理员可以访问
 */
public class GeneratorRouteConfig {
  private static final String P = "/api/generator";

  public void config(HttpRequestRouter r) {
    String t = P + "/defGenTable";
    r.post(t + "/selectTableList", new SelectTableListHandler()::handle);
    r.post(t + "/importCheck", new ImportCheckHandler()::handle);
    r.post(t + "/importTable", new ImportTableHandler()::handle);
    r.post(t + "/syncField", new SyncFieldHandler()::handle);
    r.post(t + "/findTableList", new FindTableListHandler()::handle);
    r.post(t + "/findByIds", new FindTableListHandler()::handle);
    r.post(t + "/previewCode", new PreviewCodeHandler()::handle);
    r.post(t + "/generatorCode", new GeneratorCodeHandler()::handle);
    r.get(t + "/downloadZip", new DownloadZipHandler()::handle);
    r.get(t + "/getFieldTemplate", new FieldTemplateHandler()::handle);
    r.get(t + "/getDefFileOverrideStrategy", new OverrideStrategyHandler()::handle);
    r.post(t, new TableSaveHandler()::handle);
    r.post(t + "/copy", new TableCopyHandler()::handle);
    r.put(t, new TableUpdateHandler()::handle);
    r.delete(t, new TableDeleteHandler()::handle);
    r.get(t + "/detail", new TableDetailHandler()::handle);
    r.post(t + "/query", new TableQueryHandler()::handle);
    r.post(t + "/page", new TablePageHandler()::handle);
    r.get(t + "/{id:[0-9]+}", new TableGetHandler()::handle);

    String c = P + "/defGenTableColumn";
    r.post(c + "/syncField", new ColumnSyncFieldHandler()::handle);
    Aop.get(CrudRouteRegistrar.class).register(r, P, GenTableService.COLUMN);

    String g = P + "/defGenProject";
    r.post(g + "/getDef", new ProjectDefHandler()::handle);
    r.post(g + "/anno/getProperties", new ProjectPropertiesHandler()::handle);
    r.post(g + "/download", new ProjectDownloadHandler()::handle);
    r.post(g + "/generator", new ProjectGenerateHandler()::handle);
  }
}
