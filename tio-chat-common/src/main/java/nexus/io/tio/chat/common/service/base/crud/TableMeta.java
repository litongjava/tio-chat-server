package nexus.io.tio.chat.common.service.base.crud;

import java.util.Map;

import nexus.io.db.activerecord.Db;
import nexus.io.db.activerecord.TableColumns;

public class TableMeta {
  public static Map<String, String> fields(String table) {
    return Db.use().getConfig().getMetadata().columns(table).fields();
  }

  public static boolean hasColumn(String table, String column) {
    return Db.use().getConfig().getMetadata().columns(table).has(column);
  }

  public static String column(String table, String field) {
    return fields(table).get(field);
  }

  public static String toField(String column) {
    return TableColumns.toField(column);
  }
}
