package com.klakstun.termuxgit.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.klakstun.termuxgit.data.Prefs
import com.klakstun.termuxgit.exec.ShellRunner
import com.klakstun.termuxgit.git.GitCommands
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** 推送页和设置页共用：已保存的路径 + 最近一次命令的原样输出。 */
class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val runner = ShellRunner(app)
    private val prefs = Prefs(app)

    private val _savedPath = MutableStateFlow("")
    val savedPath: StateFlow<String> = _savedPath
    private val _output = MutableStateFlow("")
    val output: StateFlow<String> = _output
    private val _failed = MutableStateFlow(false)
    val failed: StateFlow<Boolean> = _failed
    private val _running = MutableStateFlow(false)
    val running: StateFlow<Boolean> = _running

    init {
        viewModelScope.launch {
            _savedPath.value = prefs.repoPath.first()
            _output.value = prefs.lastOutput.first()
        }
    }

    fun savePath(path: String) {
        val p = path.trim()
        _savedPath.value = p
        viewModelScope.launch { prefs.setRepoPath(p) }
    }

    fun clearPath() = savePath("")

    fun pull(path: String) = run(path) { GitCommands.pull(it) }
    fun push(path: String) = run(path) { GitCommands.push(it) }
    fun refresh(path: String) = run(path) { GitCommands.status(it) }

    /** 先 add -A 再 commit，否则没有暂存内容时 commit 会直接报 nothing to commit。 */
    fun commit(path: String, message: String) =
        run(path) { "${GitCommands.addAll(it)} && ${GitCommands.commit(it, message)}" }

    private fun run(path: String, build: (String) -> String) {
        if (_running.value) return
        val p = path.trim()
        viewModelScope.launch {
            if (p.isEmpty()) {
                show("请先填写仓库路径", failed = true)
                return@launch
            }
            _running.value = true
            val r = runner.run(build(p))
            show(r.output.ifEmpty { "（无输出）" }, r.failed)
            _running.value = false
        }
    }

    private suspend fun show(text: String, failed: Boolean) {
        _output.value = text
        _failed.value = failed
        prefs.setLastOutput(text.lines().takeLast(400).joinToString("\n"))
    }
}
