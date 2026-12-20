package nexus.io.tio.chat.base.service.msg;

import java.util.Map;

import nexus.io.tio.boot.extension.sms.ChuanglanSms;
import nexus.io.tio.boot.extension.sms.SmsResult;
import nexus.io.tio.chat.common.utils.HttpClients;

/**
 * 创蓝短信：配置项 account、password、endPoint、variableEndPoint、variable
 */
public class ClSmsMsgStrategy implements MsgStrategy {

  @Override
  public MsgResult exec(MsgParam param) throws Exception {
    if (param.isDebug()) {
      return MsgResult.of(true, "Debug模式，无需发送！");
    }
    boolean variable = Boolean.parseBoolean(param.property("variable", "false"));
    String text = param.getTemplate().getStr("content");
    SmsResult result = ChuanglanSms.send(param::property, param.smsMessage(), variable,
        variable ? text : MsgTemplates.render(text, MsgTemplates.values(param)),
        (url, body) -> HttpClients.post(url, "application/json", body, Map.of()));
    return MsgResult.of(result.isSuccess(), result.getResponse());
  }
}
