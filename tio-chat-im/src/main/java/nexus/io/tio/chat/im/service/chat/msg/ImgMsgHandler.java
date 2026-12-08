package nexus.io.tio.chat.im.service.chat.msg;

import java.util.Map;

import nexus.io.tio.chat.common.consts.MsgType;
import nexus.io.tio.chat.common.model.im.chat.MessageRecord;

public class ImgMsgHandler extends AbstractMsgHandler {

  @Override
  public int type() {
    return MsgType.IMG;
  }

  @Override
  public void check(Map<String, Object> body, long roomId, long uid) {
    checkReply(body.get("replyMsgId"), roomId);
  }

  @Override
  public void fill(MessageRecord message, Map<String, Object> body) {
    fillExtraBody(message, body, "imgMsgDTO");
  }

  @Override
  public Object show(MessageRecord message, Long receiveUid) {
    return showExtraBody(message, "imgMsgDTO", true);
  }

  @Override
  public Object showReply(MessageRecord message) {
    return "图片";
  }

  @Override
  public String showContact(MessageRecord message) {
    return "[图片]";
  }
}
