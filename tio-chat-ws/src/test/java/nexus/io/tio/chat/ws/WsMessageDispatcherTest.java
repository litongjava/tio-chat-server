package nexus.io.tio.chat.ws;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class WsMessageDispatcherTest {
  @Test public void acceptsObjectAndEncodedDataButSkipsHeartbeatAndUnknownTypes() {
    StringBuilder out = new StringBuilder();
    WsMessageDispatcher dispatcher = new WsMessageDispatcher();
    WsMessageDispatcher.register(15, (ctx, session, data) -> out.append(data.getStr("key")));
    dispatcher.dispatch(null, null, "{\"type\":15,\"data\":{\"key\":\"a\"}}");
    dispatcher.dispatch(null, null, "{\"type\":\"15\",\"data\":\"{\\\"key\\\":\\\"b\\\"}\"}");
    dispatcher.dispatch(null, null, "{\"type\":2,\"data\":\"bad\"}");
    dispatcher.dispatch(null, null, "{\"type\":42,\"data\":\"bad\"}");
    assertEquals("ab", out.toString());
  }
}
