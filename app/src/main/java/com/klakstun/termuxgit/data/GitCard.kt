package com.klakstun.termuxgit.data

/**
 * Git 工具箱里的一张卡片。
 * template 里的 {key} 会被替换成用户填的内容（经过 ShellEscape.quote），{path} 是项目路径。
 * fields 是这张卡片需要填的空。
 */
data class GitCard(
    val id: String,
    val title: String,
    val template: String,
    val fields: List<CardField>,
)

/** 一个填空位。key 对应 template 里的 {key}；placeholder 只是灰色提示，不会被自动采用。 */
data class CardField(
    val key: String,
    val label: String,
    val placeholder: String = "",
)

/** 预置的卡片列表。 */
object DefaultCards {
    val list = listOf(
        GitCard(
            id = "push", title = "推送",
            template = "cd {path} && git push {remote} {branch}",
            fields = listOf(CardField("remote", "远程", "origin"), CardField("branch", "分支", "main")),
        ),
        GitCard(
            id = "pull", title = "拉取",
            template = "cd {path} && git pull {remote} {branch}",
            fields = listOf(CardField("remote", "远程", "origin"), CardField("branch", "分支", "main")),
        ),
        GitCard(
            id = "commit", title = "提交",
            template = "cd {path} && git commit -m {message}",
            fields = listOf(CardField("message", "提交信息", "update")),
        ),
        GitCard(
            id = "add", title = "暂存全部",
            template = "cd {path} && git add -A",
            fields = emptyList(),
        ),
        GitCard(
            id = "status", title = "查看状态",
            template = "cd {path} && git status",
            fields = emptyList(),
        ),
        GitCard(
            id = "log", title = "查看日志",
            template = "cd {path} && git log --oneline -n {count}",
            fields = listOf(CardField("count", "条数", "10")),
        ),
        GitCard(
            id = "init", title = "初始化仓库",
            template = "cd {path} && git init",
            fields = emptyList(),
        ),
        GitCard(
            id = "remote", title = "添加远程",
            template = "cd {path} && git remote add {name} {url}",
            fields = listOf(
                CardField("name", "名称", "origin"),
                CardField("url", "地址", "https://github.com/user/repo.git"),
            ),
        ),
    )
}
