package nexus.io.tio.chat.common.service.base.crud;

import java.util.List;

import com.jfinal.kit.Kv;

import nexus.io.db.activerecord.Row;
import nexus.io.db.activerecord.TableColumns;
import nexus.io.jfinal.aop.Aop;
import nexus.io.tio.chat.common.context.LoginContext;
import nexus.io.tio.chat.common.context.LoginSession;
import nexus.io.tio.chat.common.facade.Facades;
import nexus.io.tio.chat.common.model.IPageResp;
import nexus.io.tio.chat.common.utils.ChatErrors;
import nexus.io.tio.chat.common.utils.DbRows;
import nexus.io.tio.chat.common.utils.TimeParams;
import nexus.io.tio.chat.common.utils.Values;
import nexus.io.tio.utils.snowflake.SnowflakeIdUtils;

/** 接入 Chat 的权限、审计列及接口协议。 */
public class CrudService extends nexus.io.table.crud.CrudService<CrudDef, IPageResp<Kv>> {
  public CrudService() {
    super(IPageResp::of);
  }

  public Kv getWithDetail(CrudDef def, Long id) {
    return detail(def, id);
  }

  protected void echo(CrudDef def, List<Kv> records) {
    Aop.get(EchoService.class).fill(records, def.getEcho());
  }

  protected boolean isAdmin() {
    LoginSession session = LoginContext.get();
    return session != null && Facades.base().isAdmin(session.getUid());
  }

  protected Long owner(CrudDef def) {
    LoginSession session = LoginContext.get();
    ChatErrors.require(session != null, "请先登录");
    return def.isOwnerByUid() ? session.getUid() : session.getUserId();
  }

  protected void prepareUpdate(CrudDef def, Row row, TableColumns columns) {
    LoginSession session = LoginContext.get();
    if (session != null && session.getUserId() != null && columns.has("update_by")) {
      row.set("update_by", session.getUserId());
    }
  }

  protected void insert(CrudDef def, Row row, boolean copy) {
    if (copy || row.get("id") == null) {
      row.set("id", SnowflakeIdUtils.id());
    }
    LoginSession session = LoginContext.get();
    if (session != null && session.getUserId() != null && TableMeta.hasColumn(def.getTable(), "create_by")) {
      row.set("create_by", session.getUserId());
    }
    DbRows.save(def.getTable(), row);
  }

  protected void require(boolean condition, String message) {
    ChatErrors.require(condition, message);
  }

  protected Object parseTime(String text) {
    return TimeParams.parse(text, null);
  }

  protected Long toLong(Object value) {
    return Values.toLong(value);
  }
}
