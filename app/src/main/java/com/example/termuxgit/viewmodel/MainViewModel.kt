package com.example.termuxgit.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.termuxgit.data.Prefs
import com.example.termuxgit.data.RepoState
import com.example.termuxgit.data.treeUriToPath
import com.example.termuxgit.exec.ShellEscape
import com.example.termuxgit.exec.ShellRunner
import com.example.termuxgit.git.GitCommands
import com.example.termuxgit.git.GitStatusParser
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/** 首次启动检测的一步。passed: null=检测中，true=通过，false=未通过。 */
data class SetupStep(val title: String, val hint: String, val passed: Boolean? = null)

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val runner = ShellRunner(app)
    private val prefs = Prefs(app)

    // ---- 首次检测 ----
    private fun initialSteps() = listOf(
        SetupStep(
            "Termux 已安装",
            "未检测到 Termux（com.termux），请从 F-Droid 安装。\n" +
                "若要启用无 root 兜底通道，在 Termux 中执行：\n" +
                "mkdir -p ~/.termux && echo 'allow-external-apps=true' >> ~/.termux/termux.properties"
        ),
        SetupStep("已获得 root", "未获得 root。请在 Magisk / KernelSU 中授予本应用超级用户权限，然后点「重新检测」。"),
        SetupStep("git 可用", "在 Termux 中执行：\npkg update && pkg install git"),
        SetupStep(
            "git 用户信息已配置",
            "在 Termux 中执行：\ngit config --global user.name \"你的名字\"\n" +
                "git config --global user.email \"you@example.com\""
        ),
    )

    private val _steps = MutableStateFlow(initialSteps())
    val steps: StateFlow<List<SetupStep>> = _steps
    val setupDone: StateFlow<Boolean> = _steps
        .map { list -> list.all { it.passed == true } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    private fun setStep(index: Int, ok: Boolean) =
        _steps.update { l -> l.mapIndexed { i, s -> if (i == index) s.copy(passed = ok) else s } }

    fun runSetup() = viewModelScope.launch {
        _steps.value = initialSteps()
        val termux = try {
            getApplication<Application>().packageManager.getPackageInfo("com.termux", 0); true
        } catch (e: Exception) { false }
        setStep(0, termux)

        val root = runner.checkRoot()
        setStep(1, root)
        if (!root) { // git 相关检测依赖 root 才能可靠回读输出
            setStep(2, false); setStep(3, false); return@launch
        }
        setStep(2, runner.run("git --version").ok)
        val name = runner.run(GitCommands.getUserName()).stdout.trim()
        val email = runner.run(GitCommands.getUserEmail()).stdout.trim()
        setStep(3, name.isNotEmpty() && email.isNotEmpty())
    }

    // ---- 项目路径 ----
    val projectPath: StateFlow<String?> =
        prefs.projectPath.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    private val _needManualPath = MutableStateFlow(false)
    val needManualPath: StateFlow<Boolean> = _needManualPath
    private val _pathError = MutableStateFlow<String?>(null)
    val pathError: StateFlow<String?> = _pathError

    fun onTreePicked(uri: Uri) {
        val p = treeUriToPath(uri)
        if (p == null) {
            _pathError.value = "无法自动转换该位置的路径，请手动输入"
            _needManualPath.value = true
        } else setPath(p)
    }

    fun setPath(raw: String) = viewModelScope.launch {
        val path = raw.trim().let { if (it.length > 1) it.trimEnd('/') else it }
        if (!runner.run("test -d ${ShellEscape.quote(path)}").ok) {
            _pathError.value = "路径不存在或无权访问：$path"
            _needManualPath.value = true
            return@launch
        }
        prefs.setProjectPath(path)
        _pathError.value = null
        _needManualPath.value = false
        doRefresh()
    }

    fun requestManualPath() { _pathError.value = null; _needManualPath.value = true }
    fun dismissManualPath() { _needManualPath.value = false; _pathError.value = null }

    fun clearPath() = viewModelScope.launch {
        prefs.setProjectPath(null)
        _repo.value = null
        _repoError.value = null
    }

    // ---- 仓库状态 ----
    private val _repo = MutableStateFlow<RepoState?>(null)
    val repo: StateFlow<RepoState?> = _repo
    private val _repoError = MutableStateFlow<String?>(null)
    val repoError: StateFlow<String?> = _repoError
    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy

    fun refresh() = viewModelScope.launch { doRefresh() }

    private suspend fun doRefresh() {
        val path = prefs.projectPath.first()
        if (path == null) { _repo.value = null; _repoError.value = null; return }
        _busy.value = true
        val r = runner.run(GitCommands.status(path))
        if (r.ok) {
            _repo.value = GitStatusParser.parse(r.stdout)
            _repoError.value = null
        } else {
            _repo.value = null
            _repoError.value = r.text.ifBlank { "无法读取仓库状态" }
        }
        _busy.value = false
    }

    /** 执行一条依赖项目路径的 git 命令，完成后刷新状态。 */
    private fun exec(build: (String) -> String) = viewModelScope.launch {
        val path = prefs.projectPath.first() ?: return@launch
        _busy.value = true
        runner.run(build(path))
        _busy.value = false
        doRefresh()
    }

    fun pull() = exec { GitCommands.pull(it) }
    fun push() = exec { GitCommands.push(it) }
    fun initRepo() = exec { GitCommands.init(it) }
    fun saveRemote(url: String) = exec { GitCommands.setRemote(it, url.trim()) }

    // ---- 设置页 ----
    private val _remoteUrl = MutableStateFlow("")
    val remoteUrl: StateFlow<String> = _remoteUrl
    private val _userName = MutableStateFlow("")
    val userName: StateFlow<String> = _userName
    private val _userEmail = MutableStateFlow("")
    val userEmail: StateFlow<String> = _userEmail

    fun loadSettingsInfo() = viewModelScope.launch {
        val path = prefs.projectPath.first()
        _remoteUrl.value = if (path == null) "" else
            runner.run(GitCommands.remoteUrl(path)).takeIf { it.ok }?.stdout?.trim() ?: ""
        _userName.value = runner.run(GitCommands.getUserName()).stdout.trim()
        _userEmail.value = runner.run(GitCommands.getUserEmail()).stdout.trim()
    }

    fun saveUser(name: String, email: String) = viewModelScope.launch {
        runner.run(GitCommands.setUser(name.trim(), email.trim()))
        loadSettingsInfo()
    }
}
