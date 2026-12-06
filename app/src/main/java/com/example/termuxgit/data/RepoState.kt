package com.example.termuxgit.data

/** 单个改动文件。status 是 porcelain 的两字符状态码。 */
data class FileChange(val status: String, val path: String) {
    val label: String
        get() = when {
            status == "??" -> "未跟踪"
            status.contains('U') -> "冲突"
            status.contains('R') -> "重命名"
            status.contains('D') -> "删除"
            status.contains('A') -> "新增"
            status.contains('M') -> "修改"
            else -> status.trim()
        }
}

data class RepoState(
    val branch: String,
    val upstream: String?,
    val ahead: Int,
    val behind: Int,
    val changes: List<FileChange>,
) {
    val changedCount: Int get() = changes.size
}
