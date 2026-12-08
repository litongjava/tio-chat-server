package nexus.io.tio.chat.base.handler;

import java.time.LocalDateTime;

import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.common.service.oauth.LoginLogService;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.chat.common.utils.TimeParams;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** GET /api/base/baseLoginLog/stats/user-count */
public class LoginUserCountStatsHandler {
  public HttpResponse handle(HttpRequest request) {
    LocalDateTime now = LocalDateTime.now();
    int days = ParameterValidationUtils.optionalInt(request, "rangeDays", 30);
    LocalDateTime start = TimeParams.parse(request.getParam("start"), now.minusDays(days));
    LocalDateTime end = TimeParams.parse(request.getParam("end"), now);
    int minTimes = ParameterValidationUtils.optionalInt(request, "minTimes", 3);
    return ChatResp.ok(Aop.get(LoginLogService.class).countUsersWithMinLogins(start, end, minTimes));
  }
}
