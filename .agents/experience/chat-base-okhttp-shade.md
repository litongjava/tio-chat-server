---
name: chat-base-okhttp-shade
description: Chat Base 打包时 OkHttp 3 与 okhttp-jvm 5、Okio 1 与 okio-jvm 3 的类重叠。
---

## Symptom
Maven 能打出可执行 JAR，但 Base 的 Shade 报告 121 个 OkHttp 类和 28 个 Okio 类重叠。聚合包还会再次打入 Base 中的类。

## Cause
腾讯短信 SDK 传递引入 OkHttp 3.12.13、同版日志拦截器和 Okio 1.15.0。java-openai 的依赖同时带入 okhttp-jvm 5.4.0 和 okio-jvm 3.17.0。新旧实现的 artifactId 不同，Maven 的同名依赖仲裁不能消除重叠。

## Fix
只在 Base 排除腾讯 SDK 的 okhttp 和 logging-interceptor，显式引用与 java-openai 对齐的 logging-interceptor。网关不依赖 java-openai，继续使用 tio-cloud 的版本。

## Verification
检查 Base 依赖树和 Shade 输出；对九个可执行 JAR 的 okhttp3、okio 类与各自选定的依赖逐字节比对，包括 Brotli 和 SSE。分别只用 Base、聚合 JAR 运行腾讯 HttpConnection，带日志拦截器向回环 HTTP 服务 POST 并校验响应体。
