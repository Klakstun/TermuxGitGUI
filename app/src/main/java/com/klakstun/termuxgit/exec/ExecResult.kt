package com.klakstun.termuxgit.exec

/**
 * 命令执行结果。
 * output 是合并后的 stdout + stderr，原样保存，不做任何解析。
 * isRoot：本次是用 su 跑的，还是走 Termux 接口。
 * failed：只用来决定要不要显示报错框——su 进程退出码非 0，或根本没能把命令送出去。
 *         不看输出内容，不猜成败。
 */
data class ExecResult(
    val output: String,
    val isRoot: Boolean,
    val failed: Boolean = false,
)
