package nexus.io.tio.chat.base.service.msg;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;

import freemarker.template.TemplateException;
import nexus.io.tio.boot.extension.template.FreeMarkerText;

/**
 * 解析消息参数并用 FreeMarker 渲染模板，语法与原系统一致
 */
final class MsgTemplates {
  private MsgTemplates() {
  }

  /** [{"key":"code","value":"123"}] -> {code=123} */
  static Map<String, String> params(String json) {
    Map<String, String> result = new LinkedHashMap<>();
    if (json == null || json.isEmpty()) {
      return result;
    }
    List<JSONObject> items = JSON.parseArray(json, JSONObject.class);
    for (JSONObject item : items) {
      result.put(item.getString("key"), item.getString("value"));
    }
    return result;
  }

  /** 模板配置了脚本时，由脚本加工参数后再渲染 */
  static Map<String, Object> values(MsgParam param) {
    Map<String, Object> values = new LinkedHashMap<>(params(param.getMsg().getStr("param")));
    String script = param.getTemplate().getStr("script");
    return script == null || script.trim().isEmpty() ? values : MsgGroovy.templateValues(script, values);
  }

  static String render(String text, Map<String, ?> params) throws IOException, TemplateException {
    return FreeMarkerText.render(text, params);
  }
}
