package nexus.io.tio.chat.im.handler.user;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.im.service.ImUserInfoService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.chat.common.utils.Values;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** GET /api/im/user/getById/{id} */
public class GetUserByIdHandler {
  public HttpResponse handle(HttpRequest request) {
    Long id = Values.toLong(request.getPathVar("id"));
    ParameterValidationUtils.required(id, "id不能为空");
    ImUserInfoService service = Aop.get(ImUserInfoService.class);
    return ChatResp.ok(service.getUserInfo(id));
  }
}
