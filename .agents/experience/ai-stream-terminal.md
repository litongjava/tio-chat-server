---
name: ai-stream-terminal
description: OpenAI SSE 取消、[DONE]、关闭或失败回调重叠时，避免 Chat 重复写入终态。
---

## Symptom

下游断开后取消上游可能触发 onFailure；[DONE] 后也可能再收到 onClosed。分别处理会使同一条消息重复落库或同时走成功和失败分支。

## Cause

传输层结束通知与业务终态不是一一对应，且主动取消可与 OkHttp 回调并发或重入。

## Fix

java-openai 的流式监听器串行处理事件和显式取消，在调用上游 cancel 或业务终态回调之前先标记 finished。usage 独立于 choices 处理，避免丢失最后的计费数据。

## Verification

JDK 8 下定向运行 ChatStreamOfflineTest，模拟 cancel 同步触发 onFailure、迟到的结束事件、空 choices 的 usage 和本机 HTTP 流。8 项通过；未联调外部模型。
