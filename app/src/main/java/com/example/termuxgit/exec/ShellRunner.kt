package com.example.termuxgit.exec

import android.content.Context
import android.content.Intent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import java.io.IOException

/** 一条日志：命令 + 结果。 */
data class LogEntry(val time: Long, val command: String, val result: ExecResult)

/** 全局命令日志（界面「最近输出」和设置里的完整日志都读这里）。 */
object CommandLog {
    private val _entries = MutableStateFlow<List<LogEntry>>(emptyList())
    val entries: StateFlow<List<LogEntry>> = _entries

    fun add(command: String, result: ExecResult) {
        _entries.update { (it + LogEntry(System.currentTimeMillis(), command, result)).takeLast(100) }
    }

    fun clear() { _entries.value = emptyList() }
}

/**
 * 把命令送进 Termux 环境执行。
 * 策略：先试方式 B（root: su -c），su 不存在则退到方式 A（Termux RUN_COMMAND）。
 */
class ShellRunner(private val context: Context) {

    companion object {
        private const val TERMUX_PREFIX = "/data/data/com.termux/files/usr"
        private const val TERMUX_HOME = "/data/data/com.termux/files/home"

        /**
         * root 下的 su 环境没有 Termux 的 PATH/HOME，必须手动补上：
         * - PATH：找得到 git
         * - HOME：读得到 Termux 里的 ~/.gitconfig（user.name / 凭据配置）
         * - GIT_TERMINAL_PROMPT=0：需要密码时直接失败，而不是卡死等输入
         * - safe.directory='*'：root 访问非 root 属主的目录时，避免 git 报 "dubious ownership"
         */
        private val ENV_PREFIX =
            "export PATH=$TERMUX_PREFIX/bin:\$PATH HOME=$TERMUX_HOME " +
            "LD_LIBRARY_PATH=$TERMUX_PREFIX/lib GIT_TERMINAL_PROMPT=0 " +
            "GIT_CONFIG_COUNT=1 GIT_CONFIG_KEY_0=safe.directory GIT_CONFIG_VALUE_0='*'; "
    }

    /** 方式 B：su -c。stderr 合并进 stdout，避免管道堵塞。无 su 时抛 IOException。 */
    suspend fun runAsRoot(command: String): ExecResult = withContext(Dispatchers.IO) {
        val process = ProcessBuilder("su", "-c", command)
            .redirectErrorStream(true)
            .start()
        process.outputStream.close()
        val output = process.inputStream.bufferedReader().use { it.readText() }
        val code = process.waitFor()
        ExecResult(code, output, "")
    }

    /** 方式 A：Termux RUN_COMMAND（后台执行，拿不到输出）。 */
    fun runViaTermux(command: String): Boolean {
        return try {
            val intent = Intent().apply {
                setClassName("com.termux", "com.termux.app.RunCommandService")
                action = "com.termux.RUN_COMMAND"
                putExtra("com.termux.RUN_COMMAND_PATH", "$TERMUX_PREFIX/bin/bash")
                putExtra("com.termux.RUN_COMMAND_ARGUMENTS", arrayOf("-c", command))
                putExtra("com.termux.RUN_COMMAND_BACKGROUND", true)
                putExtra("com.termux.RUN_COMMAND_SESSION_CREATE_MODE", "always")
            }
            context.startService(intent)
            true
        } catch (e: Exception) {
            false
        }
    }

    /** 检测 root：su -c id 是否返回 uid=0。 */
    suspend fun checkRoot(): Boolean = try {
        val r = runAsRoot("id")
        r.ok && r.stdout.contains("uid=0")
    } catch (e: Exception) {
        false
    }

    /** 统一入口：优先 root，失败退到 Termux 接口；结果写入日志。 */
    suspend fun run(command: String): ExecResult {
        val full = ENV_PREFIX + command
        val result = try {
            runAsRoot(full)
        } catch (e: IOException) {
            // su 不存在 → 方式 A
            if (runViaTermux(full)) {
                ExecResult(0, "（无 root：已交给 Termux 后台执行，无法回读输出）")
            } else {
                ExecResult(-1, "", "无 root，且 Termux RUN_COMMAND 不可用（权限未授予或未开启 allow-external-apps）")
            }
        }
        CommandLog.add(command, result)
        return result
    }
}
