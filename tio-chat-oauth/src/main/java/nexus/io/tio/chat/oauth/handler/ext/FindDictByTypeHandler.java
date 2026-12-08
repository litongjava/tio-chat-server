package nexus.io.tio.chat.oauth.handler.ext;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import com.jfinal.kit.Kv;

import nexus.io.tio.chat.common.facade.Facades;
import nexus.io.tio.chat.common.utils.ChatResp;
import nexus.io.tio.chat.common.utils.ParameterValidationUtils;
import nexus.io.tio.http.common.HttpRequest;
import nexus.io.tio.http.common.HttpResponse;

/** POST /api/oauth/anyUser/dict/findDictByType */
public class FindDictByTypeHandler {
  public HttpResponse handle(HttpRequest request) {
    Kv body = ParameterValidationUtils.bodyKv(request);
    Map<String, List<Kv>> options = Facades.base().dictOptions(Collections.singletonList(body.toMap()));
    return ChatResp.ok(options.get(body.getStr("type")));
  }
}
