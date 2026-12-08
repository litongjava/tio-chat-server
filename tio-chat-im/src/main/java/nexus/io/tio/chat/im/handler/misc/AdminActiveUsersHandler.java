package nexus.io.tio.chat.im.handler.misc;

import java.time.LocalDateTime;
import java.time.LocalTime;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.im.service.ImExtraService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.chat.common.utils.TimeParams;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** GET /api/im/admin/stats/active-users */
public class AdminActiveUsersHandler {
  public HttpResponse handle(HttpRequest request) {
    LocalDateTime now = LocalDateTime.now();
    int days = ParameterValidationUtils.optionalInt(request, "rangeDays", 30);
    LocalDateTime start = TimeParams.parse(request.getParam("start"), now.minusDays(days).with(LocalTime.MIN));
    LocalDateTime end = TimeParams.parse(request.getParam("end"), now.with(LocalTime.MAX));

    int limit = ParameterValidationUtils.optionalInt(request, "limit", 200);
    ImExtraService service = Aop.get(ImExtraService.class);
    return ChatResp.ok(service.activeUsers(start, end, limit));
  }
}
