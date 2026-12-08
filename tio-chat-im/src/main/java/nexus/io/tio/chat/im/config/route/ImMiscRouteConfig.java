package nexus.io.tio.chat.im.config.route;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.common.config.route.CrudRouteRegistrar;
import nexus.io.tio.chat.im.handler.system.DatasourceTestConnectHandler;
import nexus.io.tio.chat.im.handler.system.ServerInfoHandler;
import nexus.io.tio.chat.im.handler.system.UserBindOauthHandler;
import nexus.io.tio.chat.im.handler.system.UserRegisterHandler;
import nexus.io.tio.chat.im.handler.wx.WxPortalCallbackHandler;
import nexus.io.tio.chat.im.handler.wx.WxPortalMessageHandler;
import nexus.io.tio.chat.im.handler.wx.WxPortalVerifyHandler;
import nexus.io.tio.chat.common.service.base.crud.CrudDef;
import nexus.io.tio.chat.im.handler.misc.AdminActiveUsersHandler;
import nexus.io.tio.chat.im.handler.misc.AdminHomeStatsHandler;
import nexus.io.tio.chat.im.handler.misc.AdminLoginRankHandler;
import nexus.io.tio.chat.im.handler.misc.EmojiAddHandler;
import nexus.io.tio.chat.im.handler.misc.EmojiDeleteHandler;
import nexus.io.tio.chat.im.handler.misc.EmojiListHandler;
import nexus.io.tio.chat.im.handler.misc.PrivacyGetHandler;
import nexus.io.tio.chat.im.handler.misc.PrivacyUpdateHandler;
import nexus.io.tio.chat.im.handler.misc.SendCodeHandler;
import nexus.io.tio.chat.im.handler.misc.SensitiveWordCheckHandler;
import nexus.io.tio.chat.im.handler.misc.SensitiveWordRefreshHandler;
import nexus.io.tio.chat.im.handler.misc.UserStateChangeHandler;
import nexus.io.tio.chat.im.handler.misc.UserStateListHandler;
import nexus.io.tio.http.server.router.HttpRequestRouter;

public class ImMiscRouteConfig {
  private static final String P = "/api/im";

  public void config(HttpRequestRouter r) {
    r.get(P + "/wx/portal/public", new WxPortalVerifyHandler()::handle);
    r.post(P + "/wx/portal/public", new WxPortalMessageHandler()::handle);
    r.get(P + "/wx/portal/public/callBack", new WxPortalCallbackHandler()::handle);
    r.post(P + "/user/register", new UserRegisterHandler()::handle);
    r.post(P + "/user/bindOAuth", new UserBindOauthHandler()::handle);
    r.get(P + "/defServer", new ServerInfoHandler()::handle);
    r.post(P + "/defDatasourceConfig/testConnect", new DatasourceTestConnectHandler()::handle);
    Aop.get(CrudRouteRegistrar.class).register(r, P, CrudDef.of("/defDatasourceConfig", "def_datasource_config").hidden("password")
        .like("name", "username", "url", "driver_class_name"));
    r.get(P + "/user/emoji/list", new EmojiListHandler()::handle);
    r.post(P + "/user/emoji", new EmojiAddHandler()::handle);
    r.delete(P + "/user/emoji", new EmojiDeleteHandler()::handle);
    r.post(P + "/user/state/changeState", new UserStateChangeHandler()::handle);
    r.get(P + "/user/state/list", new UserStateListHandler()::handle);
    r.get(P + "/privacy", new PrivacyGetHandler()::handle);
    r.post(P + "/privacy", new PrivacyUpdateHandler()::handle);
    r.post(P + "/sensitiveWord/refresh", new SensitiveWordRefreshHandler()::handle);
    r.post(P + "/sensitiveWord/check", new SensitiveWordCheckHandler()::handle);
    r.post(P + "/anyTenant/sendCode", new SendCodeHandler()::handle);
    r.get(P + "/admin/stats/home", new AdminHomeStatsHandler()::handle);
    r.get(P + "/admin/stats/login-rank", new AdminLoginRankHandler()::handle);
    r.get(P + "/admin/stats/active-users", new AdminActiveUsersHandler()::handle);
  }
}
