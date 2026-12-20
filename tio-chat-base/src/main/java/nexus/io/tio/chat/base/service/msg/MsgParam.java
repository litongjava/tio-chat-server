package nexus.io.tio.chat.base.service.msg;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.jfinal.kit.Kv;

import lombok.AllArgsConstructor;
import lombok.Getter;
import nexus.io.tio.boot.extension.sms.SmsMessage;

/**
 * 一次发送需要的全部数据：消息、模板、接收人和接口配置
 */
@Getter
@AllArgsConstructor
public class MsgParam {
  private final Kv msg;
  private final Kv template;
  private final List<Kv> recipients;
  private final Map<String, String> properties;

  /** 配置项是否开启调试：调试模式不调用真实渠道 */
  public boolean isDebug() {
    return "true".equalsIgnoreCase(properties.get("debug"));
  }

  public String property(String key, String defaultValue) {
    String value = properties.get(key);
    return value == null || value.isEmpty() ? defaultValue : value;
  }

  SmsMessage smsMessage() {
    List<String> phones = new ArrayList<>();
    for (Kv recipient : recipients) {
      phones.add(recipient.getStr("recipient"));
    }
    return new SmsMessage(msg.getStr("id"), template.getStr("sign"), template.getStr("template_code"), phones,
        MsgTemplates.params(msg.getStr("param")));
  }

  public String phoneNumbers() {
    StringBuilder result = new StringBuilder();
    for (Kv recipient : recipients) {
      if (result.length() > 0) {
        result.append(',');
      }
      result.append(recipient.getStr("recipient"));
    }
    return result.toString();
  }
}
