package com.example.termuxgit.exec

/**
 * Shell 转义。
 *
 * 规则（POSIX sh / bash 通用）：整体用单引号包住；内部的单引号 ' 换成 '\''
 * （结束引号 + 转义的单引号 + 重新开始引号）。单引号内除 ' 外一切字符都是字面量，
 * 所以 $ ` " \ 空格 换行 都无需处理。
 *
 * 注意：Windows/CMD 风格的 \" 转义在这里是错的，不要用。
 */
object ShellEscape {
    fun quote(s: String): String {
        if (s.isEmpty()) return "''"
        return "'" + s.replace("'", "'\\''") + "'"
    }
}
