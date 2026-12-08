package nexus.io.tio.chat.oauth.handler;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.common.model.oauth.QrIdReq;
import nexus.io.tio.chat.oauth.service.QrLoginService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.chat.common.utils.RequestUtils;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** POST /api/oauth/qrcode/scan */
public class QrScanHandler {
  public HttpResponse handle(HttpRequest request) {
    QrIdReq req = ParameterValidationUtils.parseBody(request, QrIdReq.class);
    ParameterValidationUtils.notBlank(req.getQrId(), "qrId不能为空");
    QrLoginService qrLoginService = Aop.get(QrLoginService.class);
    return ChatResp.ok(qrLoginService.scan(req.getQrId(), RequestUtils.ip(request)));
  }
}
