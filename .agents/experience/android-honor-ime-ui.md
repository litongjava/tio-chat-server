---
name: android-honor-ime-ui
description: 荣耀 FNE-AN00 实机 WebView 登录或发送按钮在 UI 树里可用，但点击后界面不变。
---

## Symptom
登录信息正确，UI 树中 Login 已启用，点击后却始终停在登录页。

## Cause
该机安全键盘覆盖了登录按钮所在的屏幕区域。UI 树仍返回键盘后面的按钮；`dumpsys input_method` 的 `mInputShown=false` 不足以排除遮挡。

## Fix
确认前台包，点击表单旁没有交互行为的空白处，让输入框失焦。用 `adb shell dumpsys window displays` 核对 `type=ime` 的 `visible=false`，重新获取按钮位置后再点。不要用无条件的返回键收键盘，以免退出测试包。

## Verification
在该机的独立 LAN 包中，失败时 IME 覆盖范围从 y=1470 开始，正好包含 Login。点击空白处后 IME 消失，点击同一按钮出现 Redirecting，随后进入测试账号的会话列表。
