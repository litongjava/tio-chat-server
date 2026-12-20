package nexus.io.tio.chat.ws;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.HashSet;
import org.junit.Test;

import nexus.io.tio.chat.common.context.LoginSession;
import nexus.io.tio.chat.common.ws.WsSessions;
import nexus.io.tio.core.Tio;
import nexus.io.tio.server.ServerChannelContext;
import nexus.io.tio.server.ServerTioConfig;
import nexus.io.tio.utils.lock.SetWithLock;

public class ChatConnectionListenerTest {
  private final ServerTioConfig config = new ServerTioConfig("reconnect-test");
  private final LoginSession phone = LoginSession.builder().uid(42L).clientId("phone").build();

  private ServerChannelContext connect(String id, LoginSession session) {
    var channel = new ServerChannelContext(config, id);
    channel.groups = new SetWithLock<>(new HashSet<>());
    channel.setClosed(false);
    WsSessions.bind(channel, session);
    Tio.bindGroup(channel, WsSessions.deviceGroup(session.getUid(), session.getClientId()));
    return channel;
  }

  @Test public void oldCloseKeepsReconnectedDeviceOnlineUntilLastConnectionCloses() {
    var old = connect("old", phone);
    var current = connect("current", phone);
    old.isWaitingClose = true;
    assertTrue(ChatConnectionListener.hasOtherConnection(old, phone));
    current.isWaitingClose = true;
    assertFalse(ChatConnectionListener.hasOtherConnection(current, phone));
    old.isWaitingClose = false;
    old.setClosed(true);
    assertFalse(ChatConnectionListener.hasOtherConnection(current, phone));
  }

  @Test public void differentDeviceOrUserDoesNotKeepThisDeviceOnline() {
    var closing = connect("closing", phone);
    connect("pc", LoginSession.builder().uid(42L).clientId("pc").build());
    connect("another-user", LoginSession.builder().uid(43L).clientId("phone").build());
    assertFalse(ChatConnectionListener.hasOtherConnection(closing, phone));
    Tio.unbindGroup(closing);
    assertFalse(ChatConnectionListener.hasOtherConnection(closing, phone));
  }
}
