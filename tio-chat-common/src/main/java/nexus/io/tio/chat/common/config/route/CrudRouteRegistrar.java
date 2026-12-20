package nexus.io.tio.chat.common.config.route;

import nexus.io.table.crud.CrudRoutes;
import nexus.io.tio.chat.common.handler.base.crud.CrudCacheHandler;
import nexus.io.tio.chat.common.handler.base.crud.CrudCopyHandler;
import nexus.io.tio.chat.common.handler.base.crud.CrudDeleteHandler;
import nexus.io.tio.chat.common.handler.base.crud.CrudDetailHandler;
import nexus.io.tio.chat.common.handler.base.crud.CrudExportHandler;
import nexus.io.tio.chat.common.handler.base.crud.CrudFindByIdsHandler;
import nexus.io.tio.chat.common.handler.base.crud.CrudGetHandler;
import nexus.io.tio.chat.common.handler.base.crud.CrudPageHandler;
import nexus.io.tio.chat.common.handler.base.crud.CrudQueryHandler;
import nexus.io.tio.chat.common.handler.base.crud.CrudSaveHandler;
import nexus.io.tio.chat.common.handler.base.crud.CrudUpdateHandler;
import nexus.io.tio.chat.common.service.base.crud.CrudDef;
import nexus.io.tio.http.server.router.HttpRequestRouter;

/**
 * 为每个通用资源注册标准接口：新增、复制、修改、删除、单条、详情、查询、按 id 查询、分页
 */
public class CrudRouteRegistrar {

  public void register(HttpRequestRouter r, String prefix, CrudDef def) {
    CrudRoutes.register(r, prefix, def, action -> switch (action) {
    case SAVE -> new CrudSaveHandler(def)::handle;
    case COPY -> new CrudCopyHandler(def)::handle;
    case UPDATE -> new CrudUpdateHandler(def)::handle;
    case DELETE -> new CrudDeleteHandler(def)::handle;
    case DETAIL -> new CrudDetailHandler(def)::handle;
    case QUERY -> new CrudQueryHandler(def)::handle;
    case FIND_BY_IDS -> new CrudFindByIdsHandler(def)::handle;
    case PAGE -> new CrudPageHandler(def)::handle;
    case CACHE -> new CrudCacheHandler()::handle;
    case EXPORT -> new CrudExportHandler(def)::handle;
    case GET -> new CrudGetHandler(def)::handle;
    });
  }
}
