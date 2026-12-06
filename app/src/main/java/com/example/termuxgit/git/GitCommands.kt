package com.example.termuxgit.git

import com.example.termuxgit.exec.ShellEscape.quote

/**
 * 命令构造器。
 * 约定：所有路径、提交信息、URL、文件名等「外部输入」一律经过 quote() 再拼接，绝不直接插值。
 */
object GitCommands {
    private fun cd(path: String) = "cd ${quote(path)}"

    // core.quotepath=false：非 ASCII 文件名（中文）不转成 \344\275... 八进制
    fun status(path: String) =
        "${cd(path)} && git -c core.quotepath=false status --porcelain=v1 -b"

    fun pull(path: String) = "${cd(path)} && git pull --rebase=false"

    fun push(path: String) = "${cd(path)} && git push"

    /** 先 add 选中的文件（-- 之后全是路径，防止文件名以 - 开头被当参数），再 commit。 */
    fun commit(path: String, msg: String, files: List<String>) =
        "${cd(path)} && " +
        "git add -- ${files.joinToString(" ") { quote(it) }} && " +
        "git commit -m ${quote(msg)}"

    fun remoteUrl(path: String) = "${cd(path)} && git remote get-url origin"

    fun branch(path: String) = "${cd(path)} && git rev-parse --abbrev-ref HEAD"

    fun init(path: String) = "${cd(path)} && git init"

    /** 已有 origin 则改地址，否则新增。 */
    fun setRemote(path: String, url: String) =
        "${cd(path)} && if git remote get-url origin >/dev/null 2>&1; " +
        "then git remote set-url origin ${quote(url)}; " +
        "else git remote add origin ${quote(url)}; fi"

    fun getUserName() = "git config --global user.name"
    fun getUserEmail() = "git config --global user.email"

    fun setUser(name: String, email: String) =
        "git config --global user.name ${quote(name)} && " +
        "git config --global user.email ${quote(email)}"
}
