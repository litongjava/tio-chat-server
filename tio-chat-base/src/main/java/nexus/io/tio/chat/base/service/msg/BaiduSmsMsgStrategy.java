package nexus.io.tio.chat.base.service.msg;

import nexus.io.tio.boot.extension.sms.BaiduSms;
import nexus.io.tio.boot.extension.sms.SmsResult;

/**
 * 百度云短信：配置项 accessKeyId、secretKey、endPoint
 */
public class BaiduSmsMsgStrategy implements MsgStrategy {

  @Override
  public MsgResult exec(MsgParam param) throws Exception {
    if (param.isDebug()) {
      return MsgResult.of(true, "Debug模式，无需发送！");
    }
    SmsResult result = BaiduSms.send(param::property, param.smsMessage());
    return MsgResult.of(result.isSuccess(), result.getResponse());
  }
}
