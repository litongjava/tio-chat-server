package nexus.io.tio.chat.oauth.config.route;

import nexus.io.tio.chat.oauth.handler.CaptchaHandler;
import nexus.io.tio.chat.oauth.handler.CheckCaptchaHandler;
import nexus.io.tio.chat.oauth.handler.CheckEmailHandler;
import nexus.io.tio.chat.oauth.handler.CheckMobileHandler;
import nexus.io.tio.chat.oauth.handler.CheckTokenHandler;
import nexus.io.tio.chat.oauth.handler.GetUserInfoHandler;
import nexus.io.tio.chat.oauth.handler.LoginHandler;
import nexus.io.tio.chat.oauth.handler.LogoutHandler;
import nexus.io.tio.chat.oauth.handler.QrConfirmHandler;
import nexus.io.tio.chat.oauth.handler.QrGenerateHandler;
import nexus.io.tio.chat.oauth.handler.QrScanHandler;
import nexus.io.tio.chat.oauth.handler.QrStatusQueryHandler;
import nexus.io.tio.chat.oauth.handler.RefreshTokenHandler;
import nexus.io.tio.chat.oauth.handler.RegisterByEmailHandler;
import nexus.io.tio.chat.oauth.handler.RegisterByMobileHandler;
import nexus.io.tio.chat.oauth.handler.SendEmailCodeHandler;
import nexus.io.tio.chat.oauth.handler.SendSmsCodeHandler;
import nexus.io.tio.chat.oauth.handler.UpdateAvatarHandler;
import nexus.io.tio.chat.oauth.handler.UpdateBaseInfoHandler;
import nexus.io.tio.chat.oauth.handler.UpdateEmailHandler;
import nexus.io.tio.chat.oauth.handler.UpdateMobileHandler;
import nexus.io.tio.chat.oauth.handler.ChangePasswordHandler;
import nexus.io.tio.chat.oauth.handler.MenuInitRouteHandler;
import nexus.io.tio.chat.oauth.handler.UpdatePasswordHandler;
import nexus.io.tio.chat.oauth.handler.VerifyTokenHandler;
import nexus.io.tio.http.server.router.HttpRequestRouter;

public class OauthRouteConfig {
  private static final String P = "/api/oauth";

  public void config(HttpRequestRouter r) {
    r.post(P + "/anyTenant/login", new LoginHandler()::handle);
    r.post(P + "/anyTenant/refresh", new RefreshTokenHandler()::handle);
    r.put(P + "/anyTenant/password", new UpdatePasswordHandler()::handle);
    r.post(P + "/anyUser/updatePassword", new ChangePasswordHandler()::handle);
    r.get(P + "/anyTenant/menu/initRoute", new MenuInitRouteHandler()::handle);
    r.post(P + "/anyUser/logout", new LogoutHandler()::handle);
    r.get(P + "/anyTenant/verify", new VerifyTokenHandler()::handle);
    r.post(P + "/check", new CheckTokenHandler()::handle);

    r.post(P + "/anyTenant/registerByEmail", new RegisterByEmailHandler()::handle);
    r.post(P + "/anyTenant/registerByMobile", new RegisterByMobileHandler()::handle);
    r.get(P + "/anyTenant/checkEmail", new CheckEmailHandler()::handle);
    r.get(P + "/anyTenant/checkMobile", new CheckMobileHandler()::handle);

    r.get(P + "/anyTenant/captcha", new CaptchaHandler()::handle);
    r.get(P + "/anyTenant/checkCaptcha", new CheckCaptchaHandler()::handle);
    r.get(P + "/anyTenant/sendSmsCode", new SendSmsCodeHandler()::handle);
    r.post(P + "/anyTenant/sendEmailCode", new SendEmailCodeHandler()::handle);

    r.get(P + "/anyTenant/qr/generate", new QrGenerateHandler()::handle);
    r.get(P + "/anyTenant/qr/status/query", new QrStatusQueryHandler()::handle);
    r.post(P + "/qrcode/scan", new QrScanHandler()::handle);
    r.post(P + "/qrcode/confirm", new QrConfirmHandler()::handle);

    r.get(P + "/anyone/getUserInfo", new GetUserInfoHandler()::handle);
    r.put(P + "/anyone/avatar", new UpdateAvatarHandler()::handle);
    r.put(P + "/anyone/mobile", new UpdateMobileHandler()::handle);
    r.put(P + "/anyone/email", new UpdateEmailHandler()::handle);
    r.put(P + "/anyone/baseInfo", new UpdateBaseInfoHandler()::handle);
  }
}
