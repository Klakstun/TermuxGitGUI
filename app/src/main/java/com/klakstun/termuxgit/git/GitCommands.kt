package com.klakstun.termuxgit.git

import com.klakstun.termuxgit.exec.ShellEscape

/**
 * Git 命令构造器。
 * 所有用户输入都必须经过 ShellEscape.quote，这是硬性要求。
 */
object GitCommands {

    fun cd(path: String) = "cd ${ShellEscape.quote(path)}"

    // -c 是 git 的全局选项，必须写在子命令 status 之前，写在后面 git 会报 unknown switch
    fun status(path: String) =
        "${cd(path)} && git -c core.quotepath=false status --porcelain=v1 -b"

    fun pull(path: String) = "${cd(path)} && git pull"

    fun push(path: String) = "${cd(path)} && git push"

    fun commit(path: String, message: String) =
        "${cd(path)} && git commit -m ${ShellEscape.quote(message)}"

    fun init(path: String) = "${cd(path)} && git init"

    fun remoteAdd(path: String, name: String, url: String) =
        "${cd(path)} && git remote add ${ShellEscape.quote(name)} ${ShellEscape.quote(url)}"

    fun remoteSetUrl(path: String, name: String, url: String) =
        "${cd(path)} && git remote set-url ${ShellEscape.quote(name)} ${ShellEscape.quote(url)}"

    fun log(path: String, count: Int) = "${cd(path)} && git log --oneline -n $count"

    fun addAll(path: String) = "${cd(path)} && git add -A"
}
