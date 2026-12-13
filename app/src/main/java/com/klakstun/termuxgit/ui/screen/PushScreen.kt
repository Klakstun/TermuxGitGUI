package com.klakstun.termuxgit.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.klakstun.termuxgit.ui.component.ErrorBox
import com.klakstun.termuxgit.ui.component.OutputBox
import com.klakstun.termuxgit.viewmodel.MainViewModel

@Composable
fun PushScreen(vm: MainViewModel = viewModel()) {
    val saved by vm.savedPath.collectAsState()
    val output by vm.output.collectAsState()
    val failed by vm.failed.collectAsState()
    val running by vm.running.collectAsState()
    // 保存的路径加载出来（或变化）后，输入框同步为它
    var pathText by remember(saved) { mutableStateOf(saved) }
    var showCommit by remember { mutableStateOf(false) }

    if (showCommit) {
        var msg by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCommit = false },
            title = { Text("提交") },
            text = {
                OutlinedTextField(
                    value = msg, onValueChange = { msg = it },
                    label = { Text("提交信息") }, minLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    enabled = msg.isNotBlank(),
                    onClick = { showCommit = false; vm.commit(pathText, msg.trim()) },
                ) { Text("提交") }
            },
            dismissButton = { TextButton(onClick = { showCommit = false }) { Text("取消") } },
        )
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("推送", style = MaterialTheme.typography.headlineSmall)

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = pathText, onValueChange = { pathText = it },
                label = { Text("仓库路径") }, placeholder = { Text("/storage/emulated/0/...") },
                singleLine = true, modifier = Modifier.weight(1f),
            )
            FilledTonalButton(onClick = { vm.savePath(pathText) }) { Text("保存") }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val pad = PaddingValues(horizontal = 4.dp)
            Button(onClick = { vm.pull(pathText) }, enabled = !running, contentPadding = pad, modifier = Modifier.weight(1f)) { Text("拉取", maxLines = 1) }
            Button(onClick = { vm.push(pathText) }, enabled = !running, contentPadding = pad, modifier = Modifier.weight(1f)) { Text("推送", maxLines = 1) }
            Button(onClick = { showCommit = true }, enabled = !running, contentPadding = pad, modifier = Modifier.weight(1f)) { Text("提交", maxLines = 1) }
            Button(onClick = { vm.refresh(pathText) }, enabled = !running, contentPadding = pad, modifier = Modifier.weight(1f)) { Text("刷新", maxLines = 1) }
            if (running) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
        }

        OutputBox(output)
        ErrorBox(visible = failed)
    }
}
