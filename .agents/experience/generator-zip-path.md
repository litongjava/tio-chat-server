---
name: generator-zip-path
description: Linux 下生成路径在替换反斜杠后可能变成 ZIP 越界路径。
---

## Symptom
`a\..\b` 和 `..\outside` 在 Linux 用 Path.normalize 后仍被当成普通文件名，转为 ZIP 条目时却包含父目录段。

## Cause
原实现先按宿主系统规则校验路径，再把反斜杠改为正斜杠；校验对象与最终写入的路径不同。

## Fix
在 tio-boot-generator 的 GeneratedFile.safePath 中先统一分隔符，再拒绝绝对路径、盘符、空路径和父目录段。文件清单、ZIP 和本地写入使用同一条已校验路径。

## Verification
独立项目 `mvn -o install` 通过；GeneratorTest.testPathsAndPolicies 覆盖两种斜杠、Windows 盘符和 UNC 路径、正常目录与四种写入策略。
