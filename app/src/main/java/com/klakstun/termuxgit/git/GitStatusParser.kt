package com.klakstun.termuxgit.git

/**
 * 只做一件事：从 `git status --porcelain=v1 -b` 的输出里取出分支行
 * （形如 "main...origin/main [ahead 1]"），没有则返回 null。
 * 仅供展示用，不拿来判断命令成败，界面上的输出仍然是原样显示。
 */
object GitStatusParser {
    fun branchLine(output: String): String? =
        output.lineSequence()
            .firstOrNull { it.startsWith("## ") }
            ?.removePrefix("## ")
}
