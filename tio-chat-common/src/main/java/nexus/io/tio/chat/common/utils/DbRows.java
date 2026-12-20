package nexus.io.tio.chat.common.utils;

import java.time.LocalDateTime;

import nexus.io.db.activerecord.Db;
import nexus.io.db.activerecord.Row;
import nexus.io.db.activerecord.TableColumns;
import nexus.io.tio.utils.snowflake.SnowflakeIdUtils;

/** 仅为实际存在的空列补齐 Chat 默认值。 */
public class DbRows {
  public static boolean save(String table, Row row) {
    TableColumns columns = Db.use().getConfig().getMetadata().columns(table);
    columns.fill(row, "id", SnowflakeIdUtils::id);
    columns.fill(row, "create_by", () -> 0L);
    columns.fill(row, "update_by", () -> row.get("create_by", 0L));
    columns.fill(row, "create_time", LocalDateTime::now);
    columns.fill(row, "update_time", LocalDateTime::now);
    columns.fill(row, "tenant_id", () -> 1L);
    columns.fill(row, "is_del", () -> 0);
    return Db.save(table, row);
  }
}
