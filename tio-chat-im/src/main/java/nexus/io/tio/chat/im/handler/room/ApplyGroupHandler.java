package nexus.io.tio.chat.im.handler.room;

import com.jfinal.kit.Kv;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.common.context.LoginContext;
import nexus.io.tio.chat.im.service.ApplyService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.chat.common.utils.Values;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** POST /api/im/room/apply/group */
public class ApplyGroupHandler {
  public HttpResponse handle(HttpRequest request) {
    Kv body = ParameterValidationUtils.bodyKv(request);
    ApplyService applyService = Aop.get(ApplyService.class);
    return ChatResp.ok(applyService.applyGroup(LoginContext.uid(), body.getStr("account"), Values.toInt(body.get("type")), body.getStr("msg")));
  }
}
