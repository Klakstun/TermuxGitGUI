package com.klakstun.termuxgit.exec

import android.content.Context
import android.content.Intent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 把命令送进 Termux 执行，拿回输出。
 *
 * 两条路径：
 *   1. 有 root：su -c，直接拿到输出
 *   2. 没 root：走 Termux 的 RUN_COMMAND，在 Termux 窗口里执行，本应用拿不到输出
 *
 * 这里不做任何环境检测。哪条能跑就跑哪条，跑不了就把异常原样显示出来。
 */
class ShellRunner(private val context: Context) {

    companion object {
        private const val PREFIX = "/data/data/com.termux/files/usr"
        private const val HOME = "/data/data/com.termux/files/home"

        /**
         * su -c 默认进的是 Android 自带 shell，没有 Termux 的 PATH/HOME，找不到 git。
         * 所以显式用 Termux 的 bash 执行，并补上环境变量。这不是环境检测，只是让命令真正进入 Termux 环境。
         * GIT_TERMINAL_PROMPT=0：需要输入密码时直接报错，而不是卡死。
         * safe.directory='*'：root 访问非 root 属主目录时，避免 "dubious ownership"。
         */
        private val ROOT_ENV =
            "export PATH=$PREFIX/bin:\$PATH HOME=$HOME LD_LIBRARY_PATH=$PREFIX/lib " +
            "GIT_TERMINAL_PROMPT=0 GIT_CONFIG_COUNT=1 " +
            "GIT_CONFIG_KEY_0=safe.directory GIT_CONFIG_VALUE_0='*'; "
    }

    suspend fun run(command: String): ExecResult = withContext(Dispatchers.IO) {
        // 先试 root
        tryRunAsRoot(command) ?: runViaTermux(command)
    }

    /** 用 su 执行。返回 null 表示没有 su（无法启动进程）。 */
    private fun tryRunAsRoot(command: String): ExecResult? {
        val wrapped = "$PREFIX/bin/bash -c ${ShellEscape.quote(ROOT_ENV + command)}"
        val process = try {
            ProcessBuilder("su", "-c", wrapped)
                .redirectErrorStream(true)
                .start()
        } catch (e: Exception) {
            return null // su 不存在，没有 root
        }
        process.outputStream.close()
        val output = process.inputStream.bufferedReader().use { it.readText() }
        val code = process.waitFor()
        // su 被拒绝时输出里会有 permission denied，原样返回，让用户自己看
        return ExecResult(output, isRoot = true, failed = code != 0)
    }

    /**
     * 通过 Termux 的 RUN_COMMAND 服务执行。
     * 用前台会话（BACKGROUND=false）打开 Termux 窗口，输出在 Termux 里看；
     * 命令结束后停住等回车，免得窗口一闪就关。本应用拿不到输出，如实告诉用户。
     */
    private fun runViaTermux(command: String): ExecResult {
        val intent = Intent().apply {
            setClassName("com.termux", "com.termux.app.RunCommandService")
            action = "com.termux.RUN_COMMAND"
            putExtra("com.termux.RUN_COMMAND_PATH", "$PREFIX/bin/bash")
            putExtra(
                "com.termux.RUN_COMMAND_ARGUMENTS",
                arrayOf("-c", "$command; echo; echo '[完成，按回车关闭]'; read -r _")
            )
            putExtra("com.termux.RUN_COMMAND_WORKDIR", HOME)
            putExtra("com.termux.RUN_COMMAND_BACKGROUND", false)
            putExtra("com.termux.RUN_COMMAND_SESSION_CREATE_MODE", "always")
        }
        return try {
            if (context.startService(intent) == null) {
                ExecResult(
                    "(找不到 Termux 的命令服务。\n" +
                        "请确认 Termux 已安装，并在 ~/.termux/termux.properties 里设置 allow-external-apps=true。)",
                    isRoot = false, failed = true
                )
            } else {
                ExecResult(
                    "(已发送到 Termux 执行。\n" +
                        "当前没有 root，应用拿不到输出，\n" +
                        "请切换到 Termux 查看结果。)",
                    isRoot = false
                )
            }
        } catch (e: Exception) {
            ExecResult(
                "(无法连接 Termux：${e.message}\n" +
                    "请确认 Termux 已安装，并且已授予本应用\n" +
                    "「在 Termux 环境中运行命令」权限。)",
                isRoot = false, failed = true
            )
        }
    }
}
