package nexus.io.tio.chat.oauth.service;

import java.io.IOException;

import com.jfinal.kit.Kv;

import nexus.io.db.activerecord.Db;
import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.boot.extension.oauth.OAuthClient;
import nexus.io.tio.boot.extension.oauth.OAuthClient.Provider;
import nexus.io.tio.chat.common.consts.ImConst;
import nexus.io.tio.chat.common.facade.Facades;
import nexus.io.tio.chat.common.model.oauth.LoginResult;
import nexus.io.tio.chat.common.service.oauth.DefUserService;
import nexus.io.tio.chat.common.utils.ChatErrors;
import nexus.io.tio.utils.environment.EnvUtils;

/**
 * Gitee、GitHub、GitCode 第三方登录：授权地址、code 换取用户信息、首次登录自动注册或按邮箱绑定
 */
public class ThirdPartyAuthService {

  private String clientId(String provider) {
    return EnvUtils.get("oauth." + provider + ".client-id", "");
  }

  private String clientSecret(String provider) {
    return EnvUtils.get("oauth." + provider + ".client-secret", "");
  }

  private String redirectUri(String provider) {
    String uri = EnvUtils.get("oauth." + provider + ".redirect-uri", "").trim();
    return uri.endsWith("/") ? uri.substring(0, uri.length() - 1) : uri;
  }

  private final OAuthClient oauth = new OAuthClient();

  private Provider resolve(String provider) {
    ChatErrors.require(provider != null, "授权类型不支持");
    return switch (provider) {
    case "gitee" -> Provider.GITEE;
    case "github" -> Provider.GITHUB;
    case "gitcode" -> Provider.GITCODE;
    default -> throw ChatErrors.of("授权类型不支持");
    };
  }

  public String authorizeUrl(String provider, String redirect) {
    Provider type = resolve(provider);
    try {
      return oauth.authorizeUrl(type, clientId(provider), redirectUri(provider), redirect);
    } catch (IllegalArgumentException e) {
      throw ChatErrors.of("第三方登录配置不完整");
    }
  }

  /**
   * 第三方登录：已绑定直接登录；否则按邮箱绑定已有账号；都没有则自动注册
   */
  public LoginResult login(String provider, String code, String ip) {
    ChatErrors.require(code != null && !code.isBlank(), "授权码不能为空");
    Provider type = resolve(provider);
    OAuthClient.Identity info;
    try {
      info = oauth.exchange(type, clientId(provider), clientSecret(provider), redirectUri(provider), code);
    } catch (IOException | IllegalArgumentException e) {
      throw ChatErrors.of("获取第三方用户信息失败");
    }
    String openId = info.id;
    String column = provider + "_open_id";
    String imColumn = provider + "_id";
    Kv user = Db.findFirstMap("select * from def_user where " + column + "=? and is_del=0 limit 1", openId);
    if (user == null) {
      String login = info.login;
      String name = info.name;
      String avatar = info.avatarUrl;
      String email = info.email;
      Kv byEmail = email == null ? null : Db.findFirstMap("select * from def_user where email=? and is_del=0 limit 1", email);
      if (byEmail != null) {
        Db.update("update def_user set " + column + "=?, avatar=coalesce(?, avatar), nick_name=coalesce(?, nick_name) where id=?", openId,
            avatar, name, byEmail.getLong("id"));
        Db.update("update im_user set " + imColumn + "=? where email=?", openId, email);
        user = Db.findFirstMap("select * from def_user where id=?", byEmail.getLong("id"));
      } else {
        String mail = email == null ? openId + "@" + provider + ".com" : email;
        DefUserService defUserService = Aop.get(DefUserService.class);
        Kv created = Db.txResult(() -> {
          Kv u = defUserService.create(ImConst.SYSTEM_TYPE_IM, mail, null, login == null ? openId : login,
              name == null ? login : name, avatar, 1, 1L);
          Db.update("update def_user set " + column + "=? where id=?", openId, u.getLong("id"));
          long uid = Facades.im().register(u.getLong("id"), u.getStr("username"), u.getStr("nick_name"), mail,
              u.getStr("avatar"), 1, 1L);
          Db.update("update im_user set " + imColumn + "=? where id=?", openId, uid);
          return u;
        });
        user = Db.findFirstMap("select * from def_user where id=?", created.getLong("id"));
      }
    }
    return Aop.get(LoginService.class).issue(user, "PC", "WEB", ip);
  }
}
