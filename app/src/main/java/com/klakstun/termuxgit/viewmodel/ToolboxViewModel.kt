package com.klakstun.termuxgit.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.klakstun.termuxgit.data.GitCard
import com.klakstun.termuxgit.data.Prefs
import com.klakstun.termuxgit.exec.ShellEscape
import com.klakstun.termuxgit.exec.ShellRunner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** 工具箱：每张卡片填的内容放在这里，滚动或切换页面都不会丢。 */
class ToolboxViewModel(app: Application) : AndroidViewModel(app) {
    private val runner = ShellRunner(app)
    private val prefs = Prefs(app)

    private val values = mutableStateMapOf<String, String>()

    private val _output = MutableStateFlow("")
    val output: StateFlow<String> = _output
    private val _failed = MutableStateFlow(false)
    val failed: StateFlow<Boolean> = _failed
    private val _running = MutableStateFlow(false)
    val running: StateFlow<Boolean> = _running

    fun valueOf(card: GitCard, key: String): String = values["${card.id}:$key"] ?: ""
    fun setValue(card: GitCard, key: String, v: String) { values["${card.id}:$key"] = v }
    fun canSend(card: GitCard): Boolean = card.fields.all { valueOf(card, it.key).isNotBlank() }

    /** 把模板里的 {path} 和 {key} 一次性替换成「转义后」的内容，再送进 Termux。 */
    fun send(card: GitCard) {
        if (_running.value) return
        viewModelScope.launch {
            val path = prefs.repoPath.first().trim()
            if (path.isEmpty()) {
                _output.value = "请先在「推送」页填写并保存仓库路径"
                _failed.value = true
                return@launch
            }
            // 单次扫描替换：用户填的内容里即使含有 {xxx}，也不会被再次替换
            val command = Regex("\\{(\\w+)\\}").replace(card.template) { m ->
                val key = m.groupValues[1]
                ShellEscape.quote(if (key == "path") path else valueOf(card, key).trim())
            }
            _running.value = true
            val r = runner.run(command)
            _output.value = r.output.ifEmpty { "（无输出）" }
            _failed.value = r.failed
            _running.value = false
        }
    }
}
