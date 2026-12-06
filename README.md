# TermuxGit

在有 root 的 Android 手机上，用图形界面操作 Termux 里的 git：选文件夹、查看状态、拉取、推送、勾选文件提交。

- 语言 / UI：Kotlin、Jetpack Compose、Material You（Android 12+ 动态取色，API 26–30 有固定配色兜底）
- 最低 Android 8.0（API 26），targetSdk 34

## 工作方式

命令通过 `su -c` 在 Termux 环境里执行（优先）；没有 root 时退到 Termux 的 `RUN_COMMAND` 接口（后台执行，读不到输出）。所有用户输入（提交信息、路径、URL、文件名）在拼接命令前都经过单引号转义。

## 前置条件

1. 已安装 Termux，并在其中 `pkg install git`
2. 已配置 `git config --global user.name / user.email`
3. 手机已 root，并授予本应用超级用户权限

## 编译

需要 JDK 17、Gradle 8.2+：

```bash
gradle wrapper --gradle-version 8.2
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/
```

## 许可证

本项目采用 **MIT + GAL**：底层许可证为 [MIT](LICENSE)，并附加 [GAL v1.0](GAL.md)（General AI-generated License）开发者声明。本项目的大部分代码由 AI 生成。
