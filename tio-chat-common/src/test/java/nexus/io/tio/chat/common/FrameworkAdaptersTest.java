package nexus.io.tio.chat.common;

import static org.junit.Assert.*;

import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.Test;

import nexus.io.model.exception.BusinessException;
import nexus.io.tio.chat.common.model.CursorPageBaseResp;
import nexus.io.tio.chat.common.utils.HttpClients;
import nexus.io.tio.chat.common.utils.LfSsePacket;
import nexus.io.tio.chat.common.utils.PublicUrls;
import nexus.io.tio.chat.common.utils.SseUtils;
import nexus.io.tio.utils.json.JsonUtils;

public class FrameworkAdaptersTest {
  @Test public void cursorPageWireFormat() {
    String json = JsonUtils.toJson(new CursorPageBaseResp<>("abc", true, List.of("one"), 1L));
    assertTrue(json.contains("\"isLast\":true"));
    assertTrue(json.contains("\"cursor\":\"abc\""));
    assertTrue(json.contains("\"list\":[\"one\"]"));
    assertTrue(json.contains("\"total\":"));
    assertTrue(CursorPageBaseResp.empty().getIsLast());
  }

  @Test public void streamsLfAndStopsOnDisconnect() {
    var bytes = new LfSsePacket("e", "中\r\n").toByteBuffer(ByteOrder.BIG_ENDIAN);
    assertEquals("event:e\ndata:中\ndata:\n\n", StandardCharsets.UTF_8.decode(bytes).toString());
    assertFalse(SseUtils.send(null, "a"));
  }

  @Test public void publicDownloadsRejectLoopback() {
    PublicUrls.require("https://8.8.8.8");
    var error = assertThrows(BusinessException.class, () -> HttpClients.getPublic("http://127.0.0.1"));
    assertTrue(error.getMessage().contains("内网"));
  }
}
