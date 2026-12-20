package nexus.io.tio.chat.base.service.msg;

import java.util.Map;

import com.jfinal.kit.Kv;

import nexus.io.tio.boot.extension.mail.HtmlMail;

/**
 * 邮件（SMTP）：配置项 hostName、smtpPort、ssl、username、password、fromName、fromEmail、charset
 */
public class MailMsgStrategy implements MsgStrategy {

  @Override
  public MsgResult exec(MsgParam param) throws Exception {
    if (param.isDebug()) {
      return MsgResult.of(true, "debug模式无需发送");
    }
    Map<String, Object> values = MsgTemplates.values(param);
    String title = MsgTemplates.render(param.getTemplate().getStr("title"), values);
    String content = MsgTemplates.render(param.getTemplate().getStr("content"), values);
    HtmlMail mail = new HtmlMail(param::property);
    for (Kv recipient : param.getRecipients()) {
      mail.addTo(recipient.getStr("recipient"), recipient.getStr("ext"));
    }
    return new MsgResult(true, title, content, mail.send(title, content));
  }
}
