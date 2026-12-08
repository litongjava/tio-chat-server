package nexus.io.tio.chat.im.service;

import com.jfinal.kit.Kv;

import nexus.io.tio.chat.common.utils.ChatErrors;

import nexus.io.db.activerecord.Db;
import nexus.io.db.activerecord.Row;
import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.common.consts.ImConst;
import nexus.io.tio.chat.common.consts.MsgType;
import nexus.io.tio.chat.common.model.im.chat.ChatMessageReq;
import nexus.io.tio.chat.im.service.chat.MessageService;
import nexus.io.tio.chat.common.utils.AccountUtils;
import nexus.io.tio.chat.common.utils.DbRows;
import nexus.io.tio.utils.snowflake.SnowflakeIdUtils;

public class ImUserService {

  public Long findUidByUserId(long userId, long tenantId) {
    return Db.queryLong("select id from im_user where user_id=? and tenant_id=? and is_del=0 limit 1", userId,
        tenantId);
  }

  public Kv getById(long uid) {
    return Db.findFirstMap("select * from im_user where id=? and is_del=0", uid);
  }

  public boolean existsEmail(String email) {
    Long id = Db.queryLong("select id from im_user where email=? and is_del=0 limit 1", email);
    return id != null;
  }

  /**
   * 创建 IM 用户，加入默认群并与系统机器人成为好友
   */
  public long register(long userId, String account, String name, String email, String avatar, Integer sex,
      long tenantId) {
    long uid = SnowflakeIdUtils.id();
    Row user = Row.by("id", uid).set("user_id", userId).set("user_type", ImConst.USER_TYPE_NORMAL).set("name", name)
        .set("avatar", avatar == null ? AccountUtils.defaultAvatar() : avatar).set("email", email == null ? "" : email)
        .set("account", account).set("sex", sex == null ? 0 : sex).set("open_id", "")
        .set("resume", "这个人还没有填写个人简介呢").set("context", 0).set("state", 0).set("tenant_id", tenantId)
        .set("create_by", 1L);
    DbRows.save("im_user", user);

    ContactService contactService = Aop.get(ContactService.class);
    RoomService roomService = Aop.get(RoomService.class);
    contactService.createContact(uid, ImConst.DEF_ROOM_ID, tenantId);
    roomService.createGroupMember(ImConst.DEF_GROUP_ID, uid, ImConst.GROUP_ROLE_MEMBER, tenantId);

    long friendRoomId = roomService.createFriendRoom(uid, ImConst.DEF_BOT_ID, tenantId);
    Aop.get(FriendService.class).createFriend(friendRoomId, uid, ImConst.DEF_BOT_ID, tenantId);
    Aop.get(ItemService.class).registerReward(uid);

    MessageService messageService = Aop.get(MessageService.class);
    ChatMessageReq agree = ChatMessageReq.of(friendRoomId, MsgType.TEXT, Kv.by("content", "我们已经成为好友了，开始聊天吧"));
    agree.setPushMessage(true);
    agree.setSkip(true);
    messageService.send(agree, uid);
    long total = Db.queryLong("select count(*) from im_user where is_del=0");
    String welcome = String.format("欢迎[%s]第%d位加入", name, total);
    ChatMessageReq groupWelcome = ChatMessageReq.of(ImConst.DEF_ROOM_ID, MsgType.BOT, Kv.by("content", welcome));
    groupWelcome.setSkip(true);
    messageService.send(groupWelcome, ImConst.DEF_BOT_ID);
    return uid;
  }

  /**
   * POST /user/register：oauth 服务创建 IM 用户。邮箱已被占用时返回 false
   */
  public boolean registerFromOauth(Kv param) {
    ChatErrors.require(param.getLong("userId") != null, "userId不能为空");
    String email = param.getStr("email");
    if (email != null && !email.isEmpty() && existsEmail(email)) {
      return false;
    }
    long tenantId = param.getLong("tenantId") == null ? 1L : param.getLong("tenantId");
    long uid = register(param.getLong("userId"), param.getStr("account"), param.getStr("name"), email,
        param.getStr("avatar"), param.getInt("sex"), tenantId);
    Db.update("update im_user set user_type=coalesce(?, user_type), gitee_id=?, github_id=?, gitcode_id=? where id=?",
        param.getInt("userType"), param.getStr("giteeId"), param.getStr("githubId"), param.getStr("gitcodeId"), uid);
    return true;
  }

  /**
   * POST /user/bindOAuth：把第三方账号绑定到邮箱对应的 IM 用户。用户不存在时返回 false
   */
  public boolean bindOAuth(Kv param) {
    Long uid = Db.queryLong("select id from im_user where email=? and is_del=0 limit 1", param.getStr("email"));
    if (uid == null) {
      return false;
    }
    bindColumn(uid, "gitee_id", param.getStr("giteeId"));
    bindColumn(uid, "github_id", param.getStr("githubId"));
    bindColumn(uid, "gitcode_id", param.getStr("gitcodeId"));
    return true;
  }

  private void bindColumn(long uid, String column, String value) {
    if (value != null && !value.trim().isEmpty()) {
      Db.update("update im_user set " + column + "=? where id=?", value, uid);
    }
  }

  public void refreshLoginInfo(long uid, String ip) {
    String ipInfo = "{\"createIp\":\"" + ip + "\",\"updateIp\":\"" + ip + "\"}";
    Db.update("update im_user set last_opt_time=now(3), ip_info=coalesce(ip_info, ?) where id=?", ipInfo, uid);
  }
}
