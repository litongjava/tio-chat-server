package nexus.io.tio.chat.generator.service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import com.jfinal.kit.Kv;

import nexus.io.db.activerecord.Config;
import nexus.io.db.activerecord.Db;
import nexus.io.db.activerecord.DbMetadata;
import nexus.io.db.activerecord.generator.ColumnMeta;
import nexus.io.db.activerecord.generator.TableMeta;
import nexus.io.tio.chat.common.utils.ChatErrors;

/** 数据源配置、访问限制以及代码生成器的字段协议。 */
class GenDbMeta {
  private static final int LOGIN_TIMEOUT_SECONDS = 5;
  private static final Pattern URL = Pattern.compile("^jdbc:(mysql|mariadb|postgresql):.*");
  /** 这些连接参数可以让驱动读取本地文件、反序列化或加载任意类 */
  private static final Pattern UNSAFE_URL = Pattern.compile(
      "(?i).*(allowLoadLocalInfile|autoDeserialize|allowUrlInLocalInfile|queryInterceptors|socketFactory|sslfactory|loggerFile|authenticationPluginClassName).*");

  List<Kv> tables(Long dsId) {
    List<Kv> result = new ArrayList<>();
    for (TableMeta table : read(dsId, DbMetadata::tables)) {
      result.add(Kv.by("name", table.name).set("comment", table.remarks));
    }
    return result;
  }

  Kv table(Long dsId, String name) {
    TableMeta table = read(dsId, connection -> DbMetadata.table(connection, name));
    ChatErrors.require(table != null, "表不存在：" + name);
    List<Kv> columns = new ArrayList<>();
    for (ColumnMeta column : table.columnMetas) {
      columns.add(Kv.by("name", column.name).set("columnType", column.type).set("dataType", column.dataType)
          .set("comment", column.remarks).set("nullable", "YES".equals(column.isNullable))
          .set("pk", "YES".equals(column.isPrimaryKey)).set("autoIncrement", column.isAutoIncrement)
          .set("columnDef", column.defaultValue).set("size", column.size));
    }
    return Kv.by("name", table.name).set("comment", table.remarks).set("columns", columns);
  }

  @SuppressWarnings("unchecked")
  List<Kv> columns(Long dsId, String tableName) {
    return (List<Kv>) table(dsId, tableName).get("columns");
  }

  private interface Reader<T> {
    T read(Connection connection) throws SQLException;
  }

  private <T> T read(Long dsId, Reader<T> reader) {
    try {
      if (dsId == null || dsId == 0) {
        Config config = Db.use().getConfig();
        Connection connection = config.getConnection();
        try {
          return reader.read(connection);
        } finally {
          config.close(connection);
        }
      }
      try (Connection connection = open(dsId)) {
        return reader.read(connection);
      }
    } catch (SQLException e) {
      throw ChatErrors.of("读取数据源失败：" + e.getMessage());
    }
  }

  /** 把其他数据库的类型名换成 GenColumns 使用的类型名 */
  static String normalizeType(String columnType) {
    String type = columnType.toLowerCase(Locale.ROOT);
    return switch (type.replaceAll("\\(.*\\)", "").trim()) {
    case "int8", "bigserial", "serial8" -> "bigint";
    case "int4", "int2", "serial", "serial4", "smallserial", "serial2" -> "int";
    case "bool", "boolean" -> "tinyint(1)";
    case "numeric", "money" -> "decimal";
    case "float8", "double precision" -> "double";
    case "float4", "real" -> "float";
    case "timestamptz", "timestamp with time zone" -> "datetime";
    case "timetz" -> "time";
    case "bytea" -> "blob";
    case "uuid", "xml" -> "text";
    default -> type;
    };
  }

  /** 数据库类型，模板按它生成 SQL */
  static String dbType(Long dsId) {
    if (dsId == null || dsId == 0) {
      return "mysql";
    }
    Kv config = Db.findFirstMap("select url from def_datasource_config where id=? and is_del=0", dsId);
    String url = config == null ? null : config.getStr("url");
    if (url == null || !url.startsWith("jdbc:")) {
      return "mysql";
    }
    String name = url.substring("jdbc:".length());
    return name.substring(0, name.indexOf(':') < 0 ? name.length() : name.indexOf(':'));
  }

  private Connection open(Long dsId) throws SQLException {
    Kv config = Db.findFirstMap("select * from def_datasource_config where id=? and is_del=0", dsId);
    ChatErrors.require(config != null, "数据源不存在");
    String url = config.getStr("url");
    ChatErrors.require(url != null && URL.matcher(url).matches(), "代码生成只支持 MySQL、MariaDB 和 PostgreSQL 数据源");
    ChatErrors.require(!UNSAFE_URL.matcher(url).matches(), "数据源连接串包含不允许的参数");
    DriverManager.setLoginTimeout(LOGIN_TIMEOUT_SECONDS);
    try {
      return DriverManager.getConnection(url, config.getStr("username"), config.getStr("password"));
    } catch (SQLException e) {
      if (e.getMessage() != null && e.getMessage().contains("No suitable driver")) {
        throw ChatErrors.of("服务没有包含这个数据库的驱动，请把驱动加入 classpath：" + config.getStr("driver_class_name"));
      }
      throw e;
    }
  }
}
