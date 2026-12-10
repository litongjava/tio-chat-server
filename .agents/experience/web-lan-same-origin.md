---
name: web-lan-same-origin
description: 让局域网 Web 包的 HTTP 和 WebSocket 一起通过当前页面的代理访问单体。
---

## Symptom
切换局域网部署目标时，仅指定 Web 代理目标不能保证已有客户端配置中的两个地址都随之切换。

## Cause
Vite 在构建时读取 `VITE_WEB_API_BASE` 和 `VITE_WEB_WS_URL`。本地配置中的绝对地址会绕过预览服务的代理；只改代理目标不会重写已经打进包的地址。

## Fix
Web 客户端使用同源 `/api` 和 `/api/ws/ws`，让 HTTP 和 WebSocket 都通过保留 `/api` 前缀的代理。用 `WEB_API_TARGET` 指定本机单体；移除本地绝对地址后重新构建。联调脚本显式指定两个相对地址。

## Verification
浏览器从局域网地址打开构建产物并登录。手机发出的私聊消息直接显示在未刷新的浏览器会话中；浏览器发送新的文本，停留在会话中的手机也实时显示。
