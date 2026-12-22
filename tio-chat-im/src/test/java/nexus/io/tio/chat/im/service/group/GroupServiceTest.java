package nexus.io.tio.chat.im.service.group;

import static org.junit.Assert.*;

import java.util.Collection;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import com.jfinal.kit.Kv;

import nexus.io.db.activerecord.Db;
import nexus.io.hook.HookCan;
import nexus.io.jfinal.aop.Aop;
import nexus.io.model.exception.BusinessException;
import nexus.io.tio.boot.extension.db.DbConfig;
import nexus.io.tio.chat.common.consts.ImConst;
import nexus.io.tio.chat.common.model.ws.WsBaseResp;
import nexus.io.tio.chat.common.service.im.RoomQueryService;
import nexus.io.tio.chat.common.ws.PushService;
import nexus.io.tio.utils.environment.EnvUtils;

public class GroupServiceTest {
  private static final long GROUP_ID = 15L;
  private static final long ROOM_ID = 150L;
  private static final long ADMIN_UID = 7L;

  private final GroupService service = new GroupService();
  private CapturedPush push;

  public static class CapturedPush extends PushService {
    private WsBaseResp message;
    private Collection<Long> receivers;

    @Override public void push(WsBaseResp message, Collection<Long> receivers) {
      this.message = message;
      this.receivers = receivers;
    }
  }

  @Before public void init() {
    EnvUtils.set("test.room.url", "jdbc:sqlite::memory:");
    DbConfig.start("main", "test.room.", 1);
    Db.update("create table im_room_group (id integer primary key, room_id integer, name text, avatar text, "
        + "allow_scan_enter integer, is_del integer default 0)");
    Db.update("create table im_group_member (id integer primary key, group_id integer, uid integer, role_id integer, "
        + "de_friend integer default 0, is_del integer default 0)");
    Db.update("insert into im_room_group (id,room_id,name,avatar,allow_scan_enter,is_del) values (?,?,?,?,?,0)",
        GROUP_ID, ROOM_ID, "旧群名", "", 1);
    Db.update("insert into im_group_member (id,group_id,uid,role_id,de_friend,is_del) values (1,?,?,?,0,0)",
        GROUP_ID, ADMIN_UID, ImConst.GROUP_ROLE_LEADER);
    Aop.put(RoomQueryService.class, new RoomQueryService());
    push = new CapturedPush();
    Aop.put(PushService.class, push);
  }

  @After public void stop() {
    HookCan.me().stop();
    Aop.close();
  }

  private Kv storedGroup() {
    return Db.findFirstMap("select * from im_room_group where id=?", GROUP_ID);
  }

  private Kv pushedData() {
    assertNotNull(push.message);
    return (Kv) push.message.getData();
  }

  @Test public void nameOnlyUpdatePreservesEmptyAvatarAndScanSetting() {
    assertTrue(service.updateRoomInfo(ADMIN_UID, ROOM_ID, "新群名", null, null));

    Kv stored = storedGroup();
    assertEquals("新群名", stored.getStr("name"));
    assertEquals("", stored.getStr("avatar"));
    assertEquals(1, stored.getInt("allow_scan_enter").intValue());
    assertEquals("新群名", pushedData().getStr("name"));
    assertEquals("", pushedData().getStr("avatar"));
    assertEquals(1, push.receivers.size());
    assertEquals(ADMIN_UID, ((Number) push.receivers.iterator().next()).longValue());
  }

  @Test public void avatarOnlyUpdatePreservesNameAndScanSetting() {
    assertTrue(service.updateRoomInfo(ADMIN_UID, ROOM_ID, null, "avatar.png", null));

    Kv stored = storedGroup();
    assertEquals("旧群名", stored.getStr("name"));
    assertEquals("avatar.png", stored.getStr("avatar"));
    assertEquals(1, stored.getInt("allow_scan_enter").intValue());
    assertEquals("旧群名", pushedData().getStr("name"));
    assertEquals("avatar.png", pushedData().getStr("avatar"));
  }

  @Test public void falseScanSettingPreservesNameAndAvatar() {
    assertTrue(service.updateRoomInfo(ADMIN_UID, ROOM_ID, null, null, false));

    Kv stored = storedGroup();
    assertEquals("旧群名", stored.getStr("name"));
    assertEquals("", stored.getStr("avatar"));
    assertEquals(0, stored.getInt("allow_scan_enter").intValue());
  }

  @Test public void explicitBlankValuesAndOverlongNamesAreRejected() {
    assertThrows(BusinessException.class, () -> service.updateRoomInfo(ADMIN_UID, ROOM_ID, "", null, null));
    assertThrows(BusinessException.class, () -> service.updateRoomInfo(ADMIN_UID, ROOM_ID, "   ", null, null));
    assertThrows(BusinessException.class, () -> service.updateRoomInfo(ADMIN_UID, ROOM_ID, "12345678901234567", null, null));
    BusinessException avatarError = assertThrows(BusinessException.class,
        () -> service.updateRoomInfo(ADMIN_UID, ROOM_ID, null, "", null));
    assertEquals("群头像不能为空", avatarError.getMessage());

    Kv stored = storedGroup();
    assertEquals("旧群名", stored.getStr("name"));
    assertEquals("", stored.getStr("avatar"));
    assertNull(push.message);
  }

  @Test public void ordinaryMemberCannotUpdateAnyField() {
    Db.update("update im_group_member set role_id=? where group_id=? and uid=?", ImConst.GROUP_ROLE_MEMBER, GROUP_ID, ADMIN_UID);

    assertFalse(service.updateRoomInfo(ADMIN_UID, ROOM_ID, "越权群名", null, null));
    assertEquals("旧群名", storedGroup().getStr("name"));
    assertNull(push.message);
  }
}
