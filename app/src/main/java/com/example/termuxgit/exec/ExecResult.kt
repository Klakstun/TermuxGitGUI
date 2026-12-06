package com.example.termuxgit.exec

/** 一次命令执行的结果。 */
data class ExecResult(val code: Int, val stdout: String, val stderr: String = "") {
    val ok: Boolean get() = code == 0
    /** 供界面展示：stdout + stderr 合并后去首尾空白。 */
    val text: String get() = (stdout + if (stderr.isNotBlank()) "\n$stderr" else "").trim()
}
