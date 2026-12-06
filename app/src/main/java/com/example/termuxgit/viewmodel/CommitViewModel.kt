package com.example.termuxgit.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.termuxgit.data.FileChange
import com.example.termuxgit.data.Prefs
import com.example.termuxgit.exec.ShellRunner
import com.example.termuxgit.git.GitCommands
import com.example.termuxgit.git.GitStatusParser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class CommitViewModel(app: Application) : AndroidViewModel(app) {
    private val runner = ShellRunner(app)
    private val prefs = Prefs(app)

    private val _files = MutableStateFlow<List<FileChange>>(emptyList())
    val files: StateFlow<List<FileChange>> = _files
    private val _selected = MutableStateFlow<Set<String>>(emptySet())
    val selected: StateFlow<Set<String>> = _selected
    private val _message = MutableStateFlow("")
    val message: StateFlow<String> = _message
    private val _autoPush = MutableStateFlow(true)
    val autoPush: StateFlow<Boolean> = _autoPush
    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        viewModelScope.launch { _autoPush.value = prefs.autoPush.first() }
        load()
    }

    /** 读取改动文件列表，默认全选。 */
    fun load() = viewModelScope.launch {
        val path = prefs.projectPath.first() ?: return@launch
        _busy.value = true
        val r = runner.run(GitCommands.status(path))
        if (r.ok) {
            val list = GitStatusParser.parse(r.stdout).changes
            _files.value = list
            _selected.value = list.map { it.path }.toSet()
        } else _error.value = r.text
        _busy.value = false
    }

    fun toggle(path: String) { _selected.value = _selected.value.let { if (path in it) it - path else it + path } }
    fun selectAll() { _selected.value = _files.value.map { it.path }.toSet() }
    fun selectNone() { _selected.value = emptySet() }
    fun setMessage(m: String) { _message.value = m }
    fun setAutoPush(v: Boolean) { _autoPush.value = v; viewModelScope.launch { prefs.setAutoPush(v) } }

    /** 提交（可选自动推送）。成功后回调 onDone。 */
    fun commit(onDone: () -> Unit) = viewModelScope.launch {
        val path = prefs.projectPath.first() ?: return@launch
        val chosen = _files.value.map { it.path }.filter { it in _selected.value }
        if (chosen.isEmpty() || _message.value.isBlank()) return@launch
        _busy.value = true
        _error.value = null
        val c = runner.run(GitCommands.commit(path, _message.value.trim(), chosen))
        if (!c.ok) {
            _error.value = "提交失败：\n${c.text}"; _busy.value = false; return@launch
        }
        if (_autoPush.value) {
            val p = runner.run(GitCommands.push(path))
            if (!p.ok) {
                _error.value = "提交成功，但推送失败：\n${p.text}"; _busy.value = false; return@launch
            }
        }
        _busy.value = false
        onDone()
    }
}
