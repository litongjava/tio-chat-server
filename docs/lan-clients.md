# 用同一局域网的 Web 和 Android 验证单体

电脑运行 `tio-chat-all`，手机只需要通过 Wi-Fi 访问电脑。示例中电脑的地址是 `192.168.31.151`；如果网卡地址变化，请同步修改监听地址和客户端配置。无需公网网关、Nacos 或 `adb reverse`。

## 启动单体

本次联调使用本机独立库 `tio_chat_local_test`。它是业务库和 IM 库的测试副本，不会将测试消息写回两个来源库。两个来源库的同名表 `base_config`、`secure_invoke_record`、`worker_node` 在测试副本中选用业务库版本；这不是生产数据合并方案。复用副本即可，不需要每次重新导入。

在后端仓库的 PowerShell 终端运行。示例从凭据对话框读取 MySQL 凭据，只监听指定网卡，并使用为本次测试预留的 Redis 逻辑库：

```powershell
$lan = '192.168.31.151'
$db = Get-Credential -Message '本机聊天测试库的 MySQL 用户和密码'
$env:JDBC_URL = 'jdbc:mysql://127.0.0.1:3306/tio_chat_local_test?serverTimezone=Asia/Shanghai&characterEncoding=utf8&allowPublicKeyRetrieval=true&useSSL=false'
$env:JDBC_USER = $db.UserName
$env:JDBC_PSWD = $db.GetNetworkCredential().Password
try {
  java -jar tio-chat-all/target/tio-chat-server.jar "--server.address=$lan" --redis.database=15 --jdbc.showSql=false
} finally {
  Remove-Item Env:JDBC_PSWD
}
```

## 连接客户端

- **Web**：在客户端的 `.env.web.local` 中设置 `WEB_API_TARGET=http://192.168.31.151:18760`。浏览器使用同源 `/api` 和 `/api/ws/ws`，由开发或预览服务保留前缀转发。在客户端目录执行 `pnpm build:web`，再执行 `pnpm preview:web`，打开 `http://192.168.31.151:6131`。发布到其他静态服务器时也要配置 `/api` 的 HTTP 和 WebSocket 代理。
- **Android**：HTTP 基址为 `http://192.168.31.151:18760/api`，WebSocket 为 `ws://192.168.31.151:18760/api/ws/ws`。重新从源码打包时，将两个地址分别写入客户端 `local.yaml` 的 `backend.base_url`、`backend.ws_url`，使用 `active_config: local`。手机上的 `127.0.0.1` 不是电脑，调试包也不应替换已安装的正式包。

## 验收

1. 从电脑和手机网络分别请求 `http://192.168.31.151:18760/health`，确认 `data` 为 `ok`。从 Web 的 `6131` 端口请求 `/api/system/anyTenant/storage/provider`，确认能从数据库读到配置。这两项都不代表消息已投递。
2. 在 Web 和手机上分别用两个互为好友的测试账号登录，打开双方的单聊，不要向默认群发测试消息。
3. Web 发送一条唯一文本，在手机会话中确认；手机回复另一条唯一文本，观察 Web 不刷新即可收到。重新打开会话，核对两条消息仍在。通过消息 id 区分实时投递、历史加载和重复投递。
4. 使用独立的测试登录验证令牌刷新：新令牌应能访问会话，已消费的刷新令牌不能再次使用。不要把令牌写入文档或截图。

## 本次实测结果（2026-12-10）

- Web 通过 `dsb server` 在浏览器中登录，荣耀 70 真机通过 Wi-Fi 登录独立测试包 `com.miwang.app.lanqa`。两端连接同一个单体，没有使用公网地址或 USB 端口转发。测试包与手机上的原有应用并存。
- 手机进入好友会话后能看到 Web 先前发送的消息。从手机回复，Web 不刷新即可看到；保持手机会话打开，再从 Web 发送另一条文本，手机也实时显示。手机返回会话列表再进入，三条文本仍在。
- 接口测试另外验证了历史消息、已读、撤回和令牌刷新；刷新成功后，再次提交旧刷新令牌返回业务码 `406`。文件上传、群聊和音视频通话未做本次双端验收。
