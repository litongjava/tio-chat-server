package nexus.io.tio.chat.base.service.msg;

import nexus.io.tio.boot.extension.sms.SmsResult;
import nexus.io.tio.boot.extension.sms.TencentSms;

/**
 * 腾讯云短信：配置项 secretId、secretKey、endpoint、region、sdkAppId
 */
public class TencentSmsMsgStrategy implements MsgStrategy {

  @Override
  public MsgResult exec(MsgParam param) throws Exception {
    if (param.isDebug()) {
      return MsgResult.of(true, "debug模式无需发送");
    }
    SmsResult result = TencentSms.send(param::property, param.smsMessage());
    return MsgResult.of(result.isSuccess(), result.getResponse());
  }
}
