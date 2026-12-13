package com.klakstun.termuxgit.exec

/**
 * Shell 参数转义。
 *
 * 必须用单引号包裹 + 内部单引号替换为 '\''，
 * 这是 POSIX shell 唯一安全的通用转义方式。
 *
 * 错误示范（不要这样写）：
 *   "\\"" + s + "\\""        // Windows 风格，在 sh 里不成立
 *   s.replace("\"", "\\\"")  // 只处理双引号，$ 和 ` 会漏
 */
object ShellEscape {
    fun quote(s: String): String {
        if (s.isEmpty()) return "''"
        return "'" + s.replace("'", "'\\''") + "'"
    }
}
