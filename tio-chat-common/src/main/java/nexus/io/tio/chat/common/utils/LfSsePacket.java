package nexus.io.tio.chat.common.utils;

import nexus.io.http.common.sse.SsePacket;

/**
 * 以 LF 分行的 SSE 事件：客户端按 "\n\n" 切分事件，CRLF 结尾的事件它无法识别
 */
public class LfSsePacket extends SsePacket {
  private static final long serialVersionUID = 1L;

  public LfSsePacket(String event, String data) {
    super(event, data);
    lineEnding(LineEnding.LF).multiline(true);
  }
}
