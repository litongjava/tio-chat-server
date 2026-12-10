---
name: redis-online-push
description: 联调时消息发送接口成功，但收件人的 WebSocket 收不到消息。
---

## Symptom
双方登录、单聊房间校验、WebSocket 握手和发送接口均成功，接收方却在读到第一帧应用消息前超时。

## Cause
消息落库后，`MessageService.deliver` 异步调用 `OnlineService.onlineOf` 筛选在线收件人。部署环境的 Redis 不支持 `ZMSCORE`，查询抛错后不会推送；发送接口成功不代表已投递。好友和群成员的在线状态也使用这个方法。

## Fix
用 Jedis pipeline 批量执行 `ZSCORE`，同步后按原顺序匹配用户。分值为零仍表示在线，只有空回复表示不在线；不要放宽消息帧断言。

## Verification
在部署环境中，`COMMAND INFO ZMSCORE` 返回空，服务日志报告不识别该命令。在独立启动的同版本 Redis 上直接运行修复后的 `onlineOf`，混合在线/离线、零分、重复用户、全部离线和空输入均返回预期集合。
重启单体后，在 Web 代理与直连端之间双向发送新的测试消息，两次都收到 `receiveMessage`，且 `data.message.id` 和 `data.message.body.content` 与对应发送结果匹配。
