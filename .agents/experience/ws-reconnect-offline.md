---
name: ws-reconnect-offline
description: 同一设备的旧 WebSocket 关闭后，新连接仍健康，但用户从 Redis 在线集合消失，聊天页漏收公告。
---

## Symptom
手机在当前群聊天页未收到新公告，但查看全部可以读到它。客户端连接状态健康，Redis 用户、设备和群在线记录却都缺失。区别于批量 ZSCORE 不兼容：此时单独查这个用户的 ZSCORE 也是空。

## Cause
同一 uid + clientId 的连接共用设备在线记录。当新连接先握手、旧连接后关闭时，原 `ChatConnectionListener` 不检查仍在使用的连接，直接执行 `offline` 和 `leaveAll`。`MessageService.deliver` 只给在线成员推送。Tio 的 `onBeforeClose` 在移除分组成员前执行，组里可能还有正在关闭的通道。

## Fix
在 `OnlineService` 的用户同步锁内，检查本节点已绑定的设备组。排除当前通道及正在关闭、已关闭和已移除的通道。仍有活动连接时跳过旧连接的下线和通话清理，不修改公告 API 或 Redis 结构。

## Verification
用两个相同 uid、clientId 的 Tio 通道和替身服务回放握手与关闭。旧 JAR 在关闭第一条连接时错误下线并调用一次 `leaveAll`，新 JAR 保持在线且只在最后断开时清理。`ChatConnectionListenerTest` 覆盖同设备重连、同时关闭、跨设备和跨用户。单体重启后两台 Android 自动重连，双向各发一条新公告，接收端不切页、不刷新即出现对应的唯一消息。未验证跨节点重连。
