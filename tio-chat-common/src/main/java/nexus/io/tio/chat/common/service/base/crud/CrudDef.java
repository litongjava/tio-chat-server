package nexus.io.tio.chat.common.service.base.crud;

import java.util.HashMap;
import java.util.Map;

/** Chat 的审计列约定、回显规则以及两种登录标识。 */
public class CrudDef extends nexus.io.table.crud.CrudDef<CrudDef, CrudHook> {
  private final Map<String, String> echo = new HashMap<>();
  private boolean ownerByUid;

  public CrudDef(String path, String table) {
    super(path, table);
    managed("create_by", "create_time", "update_by", "update_time", "tenant_id").softDelete("is_del");
  }

  public static CrudDef of(String path, String table) {
    return new CrudDef(path, table);
  }

  public CrudDef echo(String field, String rule) {
    echo.put(field, rule);
    return this;
  }

  public Map<String, String> getEcho() {
    return echo;
  }

  public CrudDef ownedBy(String column, boolean byUid) {
    ownerByUid = byUid;
    return ownedBy(column);
  }

  public boolean isOwnerByUid() {
    return ownerByUid;
  }
}
