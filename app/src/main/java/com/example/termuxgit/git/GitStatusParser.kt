package com.example.termuxgit.git

import com.example.termuxgit.data.FileChange
import com.example.termuxgit.data.RepoState

/**
 * 解析 `git status --porcelain=v1 -b`：
 *   ## main...origin/main [ahead 2, behind 1]
 *    M src/Main.kt
 *   ?? newfile.txt
 * 文件行格式固定为「XY␣路径」：前两个字符是状态码，第 3 个是空格，其余全是路径（可含空格）。
 */
object GitStatusParser {
    private val AHEAD = Regex("""ahead (\d+)""")
    private val BEHIND = Regex("""behind (\d+)""")
    private const val STATUS_CHARS = " MADRCUT?!"

    fun parse(output: String): RepoState {
        var branch = ""
        var upstream: String? = null
        var ahead = 0
        var behind = 0
        val changes = mutableListOf<FileChange>()

        for (line in output.lines()) {
            if (line.isBlank()) continue
            if (line.startsWith("## ")) {
                val info = line.removePrefix("## ")
                val bracket = info.indexOf(" [")
                val head = if (bracket >= 0) info.substring(0, bracket) else info
                val tail = if (bracket >= 0) info.substring(bracket) else ""
                when {
                    head.startsWith("No commits yet on ") -> branch = head.removePrefix("No commits yet on ")
                    head.startsWith("Initial commit on ") -> branch = head.removePrefix("Initial commit on ")
                    head.startsWith("HEAD (no branch)") -> branch = "(游离 HEAD)"
                    else -> {
                        val parts = head.split("...", limit = 2)
                        branch = parts[0]
                        upstream = parts.getOrNull(1)
                    }
                }
                ahead = AHEAD.find(tail)?.groupValues?.get(1)?.toIntOrNull() ?: 0
                behind = BEHIND.find(tail)?.groupValues?.get(1)?.toIntOrNull() ?: 0
            } else if (line.length >= 4 && line[2] == ' ' &&
                STATUS_CHARS.indexOf(line[0]) >= 0 && STATUS_CHARS.indexOf(line[1]) >= 0
            ) {
                // 过滤掉混进来的 warning:/hint: 等非状态行
                val status = line.substring(0, 2)
                var path = line.substring(3)
                // 重命名/复制：「旧 -> 新」，取新路径
                if (status.contains('R') || status.contains('C')) path = path.substringAfter(" -> ")
                changes += FileChange(status, unquote(path))
            }
        }
        return RepoState(branch, upstream, ahead, behind, changes)
    }

    /** 含空格/特殊字符的路径会被 git 用双引号包起来并做 C 风格转义。 */
    private fun unquote(p: String): String {
        if (p.length < 2 || !p.startsWith('"') || !p.endsWith('"')) return p
        val sb = StringBuilder()
        var i = 1
        while (i < p.length - 1) {
            val c = p[i]
            if (c == '\\' && i + 1 < p.length - 1) {
                i++
                sb.append(when (p[i]) { 'n' -> '\n'; 't' -> '\t'; else -> p[i] })
            } else sb.append(c)
            i++
        }
        return sb.toString()
    }
}
