# TermuxGit

在有 root 的 Android 手机上，用图形界面操作 Termux 里的 git：选文件夹、查看状态、拉取、推送、勾选文件提交。

- 语言 / UI：Kotlin、Jetpack Compose、Material You（Android 12+ 动态取色，API 26–30 有固定配色兜底）
- 最低 Android 8.0（API 26），targetSdk 34

## 定位

这个应用只做一件事：把一行文字送进 Termux 执行，然后把输出原样显示。不检查环境、不解析返回结果、不猜测命令是否成功。

- 有 root：`su -c`（显式调用 Termux 的 bash），原样显示输出。
- 没 root：走 Termux `RUN_COMMAND`，在 Termux 窗口里执行，输出在 Termux 里看。

## 界面

底部三个选项卡：**推送**（保存路径 + 拉取 / 推送 / 提交 / 刷新）、**工具箱**（每条命令一张可填空的卡片）、**设置**。

## 前置条件

1. Termux 里已 `pkg install git` 并配置 `user.name / user.email`
2. 无 root 时：`allow-external-apps=true`，并授予本应用 RUN_COMMAND 权限（见应用内「设置」）

## 编译

需要 JDK 17、Gradle 8.2+：

```bash
gradle wrapper --gradle-version 8.2
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/
```

## 许可证

本项目采用 **MIT + GAL**：底层许可证为 [MIT](LICENSE)，并附加 [GAL v1.0](GAL.md)（General AI-generated License）开发者声明。本项目的大部分代码由 AI 生成。
