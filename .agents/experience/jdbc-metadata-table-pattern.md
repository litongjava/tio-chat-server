---
name: jdbc-metadata-table-pattern
description: JDBC 表名含下划线时，读取一张表的元数据可能混入另一张表的列。
---

## Symptom
查询 `a_b` 的字段可能同时返回 `axb` 的字段，导致按表填充或生成代码时使用错误的列。

## Cause
JDBC 的 `getTables` 和 `getColumns` 接收的是模式，`_` 和 `%` 有通配含义。只按表名缓存还会跨数据源或 schema 复用字段。

## Fix
在 java-db 的 `DbMetadata` 中精确核对返回的 `TABLE_NAME` 和当前 `TABLE_SCHEM`。每个 ActiveRecord Config 单独缓存，以 catalog、schema 和表名为键；外部连接读取生成器元数据时不复用缓存。

## Verification
JDK 8 离线运行 `DbMetadataTest`，SQLite 中同时创建 `a_b` 和 `axb` 验证列隔离，另用同名配置和代理连接验证数据源、schema 隔离。
