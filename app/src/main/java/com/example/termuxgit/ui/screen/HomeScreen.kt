@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.termuxgit.ui.screen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.termuxgit.exec.CommandLog
import com.example.termuxgit.ui.component.OutputLog
import com.example.termuxgit.viewmodel.MainViewModel

@Composable
fun HomeScreen(vm: MainViewModel, onCommit: () -> Unit, onSettings: () -> Unit) {
    val path by vm.projectPath.collectAsState()
    val repo by vm.repo.collectAsState()
    val repoError by vm.repoError.collectAsState()
    val busy by vm.busy.collectAsState()
    val manual by vm.needManualPath.collectAsState()
    val pathError by vm.pathError.collectAsState()
    val log by CommandLog.entries.collectAsState()
    var logExpanded by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) vm.onTreePicked(uri)
    }
    LaunchedEffect(Unit) { vm.refresh() }

    if (manual) {
        ManualPathDialog(
            initial = path ?: "/storage/emulated/0/",
            error = pathError,
            onConfirm = { vm.setPath(it) },
            onDismiss = { vm.dismissManualPath() },
        )
    }

    Scaffold(topBar = {
        TopAppBar(title = { Text("Termux Git") }, actions = { TextButton(onClick = onSettings) { Text("设置") } })
    }) { pad ->
        Column(Modifier.padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // 项目路径：点击更换
            Card(Modifier.fillMaxWidth().clickable { picker.launch(null) }) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("项目路径（点击更换）", style = MaterialTheme.typography.labelMedium)
                        Text(path ?: "未选择文件夹", style = MaterialTheme.typography.bodyLarge)
                    }
                    TextButton(onClick = { vm.requestManualPath() }) { Text("手动输入") }
                }
            }

            // 仓库状态
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("仓库状态", style = MaterialTheme.typography.titleMedium)
                    if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                    val r = repo
                    when {
                        r != null -> {
                            Text("分支：${r.branch}" + (r.upstream?.let { "  →  $it" } ?: "（无上游）"))
                            Text("待提交文件：${r.changedCount}")
                            Text("领先远程 ${r.ahead} 个 / 落后 ${r.behind} 个 commit")
                        }
                        repoError != null -> {
                            Text(repoError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            Text("若不是 git 仓库，可到「设置」里初始化。", style = MaterialTheme.typography.bodySmall)
                        }
                        else -> Text("请先选择项目文件夹")
                    }
                }
            }

            // 操作按钮
            val enabled = path != null && !busy
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val m = Modifier.weight(1f)
                val pad4 = PaddingValues(horizontal = 4.dp)
                Button(onClick = { vm.pull() }, enabled = enabled, modifier = m, contentPadding = pad4) { Text("拉取", maxLines = 1) }
                Button(onClick = { vm.push() }, enabled = enabled, modifier = m, contentPadding = pad4) { Text("推送", maxLines = 1) }
                Button(onClick = onCommit, enabled = enabled && repo != null, modifier = m, contentPadding = pad4) { Text("提交", maxLines = 1) }
                FilledTonalButton(onClick = { vm.refresh() }, enabled = enabled, modifier = m, contentPadding = pad4) { Text("刷新", maxLines = 1) }
            }

            // 输出日志：默认只看最近一条，可展开
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("最近输出", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                TextButton(onClick = { logExpanded = !logExpanded }) { Text(if (logExpanded) "收起" else "展开") }
            }
            OutputLog(
                entries = if (logExpanded) log else log.takeLast(1),
                modifier = if (logExpanded) Modifier.fillMaxWidth().weight(1f)
                else Modifier.fillMaxWidth().heightIn(max = 140.dp),
            )
        }
    }
}

@Composable
private fun ManualPathDialog(initial: String, error: String?, onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var text by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("输入项目路径") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = text, onValueChange = { text = it }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (error != null) Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(text) }) { Text("确定") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } },
    )
}
