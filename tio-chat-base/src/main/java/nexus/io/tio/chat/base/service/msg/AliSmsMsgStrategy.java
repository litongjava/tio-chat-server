package nexus.io.tio.chat.base.service.msg;

import nexus.io.tio.boot.extension.sms.AliSms;
import nexus.io.tio.boot.extension.sms.SmsResult;

/**
 * 阿里云短信：配置项 accessKeyId、accessKeySecret、endpoint、regionId
 */
public class AliSmsMsgStrategy implements MsgStrategy {

  @Override
  public MsgResult exec(MsgParam param) throws Exception {
    if (param.isDebug()) {
      return MsgResult.of(true, "debug模式无需发送");
    }
    SmsResult result = AliSms.send(param::property, param.smsMessage());
    return MsgResult.of(result.isSuccess(), result.getResponse());
  }
}
