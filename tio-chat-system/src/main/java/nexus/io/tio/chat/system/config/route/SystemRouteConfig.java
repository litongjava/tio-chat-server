package nexus.io.tio.chat.system.config.route;

import nexus.io.tio.chat.system.handler.ConfigBatchUpdateHandler;
import nexus.io.tio.chat.system.handler.ConfigInitHandler;
import nexus.io.tio.chat.system.handler.ConfigListHandler;
import nexus.io.tio.chat.system.handler.ConfigUpdateHandler;
import nexus.io.tio.chat.system.handler.MapReverseHandler;
import nexus.io.tio.chat.system.handler.MapStaticHandler;
import nexus.io.tio.chat.system.handler.MapTranslateHandler;
import nexus.io.tio.chat.system.handler.ModelListHandler;
import nexus.io.tio.chat.system.handler.OssTokenHandler;
import nexus.io.tio.chat.system.handler.StorageProviderHandler;
import nexus.io.tio.chat.system.handler.TranslateSegmentHandler;
import nexus.io.tio.chat.system.handler.TranslateStreamHandler;
import nexus.io.tio.chat.system.handler.TranslateTextHandler;
import nexus.io.tio.http.server.router.HttpRequestRouter;

public class SystemRouteConfig {
  private static final String P = "/api/system";

  public void config(HttpRequestRouter r) {
    r.get(P + "/anyTenant/config/init", new ConfigInitHandler()::handle);
    r.get(P + "/anyTenant/ossToken", new OssTokenHandler()::handle);
    r.get(P + "/anyTenant/storage/provider", new StorageProviderHandler()::handle);
    r.get(P + "/anyTenant/config/list", new ConfigListHandler()::handle);
    r.put(P + "/anyTenant/config/update", new ConfigUpdateHandler()::handle);
    r.put(P + "/anyTenant/config/batchUpdate", new ConfigBatchUpdateHandler()::handle);
    r.get(P + "/model/list", new ModelListHandler()::handle);
    r.get(P + "/anyTenant/map/coord/translate", new MapTranslateHandler()::handle);
    r.get(P + "/anyTenant/map/geocoder/reverse", new MapReverseHandler()::handle);
    r.get(P + "/anyTenant/map/static", new MapStaticHandler()::handle);
    r.post(P + "/anyTenant/translate/text", new TranslateTextHandler()::handle);
    r.post(P + "/anyTenant/translate/segment", new TranslateSegmentHandler()::handle);
    r.get(P + "/anyTenant/translate/stream", new TranslateStreamHandler()::handle);
  }
}
