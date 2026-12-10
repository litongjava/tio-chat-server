---
name: redis-refresh-token
description: 密码登录成功但首次调用 refresh 接口返回业务码 500。
---

## Symptom
刚登录得到的 refresh token 第一次调用 `/api/oauth/anyTenant/refresh` 就返回 HTTP 200、`success=false`、业务码 500。

## Cause
`TokenService.consumeRefreshToken` 依赖部署环境不支持的 Redis `GETDEL` 命令。

## Fix
用一个 Redis Lua 脚本原子执行 `GET` 和 `DEL`。单独发两条命令会让并发请求有机会消费同一凭据两次。

## Verification
独立 Redis 回归脚本 `scripts/VerifyRedisCompatibility.java` 用两个线程同时消费一个测试 refresh token，只有一个拿到关联会话，后续再消费返回空。
部署修复后，真实 HTTP 接口首次刷新返回业务码 200，签发的新 token 和 refresh token 均不同于旧值。再次提交原 refresh token 返回 `success=false`、业务码 406。
