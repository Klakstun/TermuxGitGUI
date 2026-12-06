@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.termuxgit.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.termuxgit.ui.component.FileRow
import com.example.termuxgit.viewmodel.CommitViewModel

@Composable
fun CommitScreen(onBack: () -> Unit, vm: CommitViewModel = viewModel()) {
    val files by vm.files.collectAsState()
    val selected by vm.selected.collectAsState()
    val message by vm.message.collectAsState()
    val autoPush by vm.autoPush.collectAsState()
    val busy by vm.busy.collectAsState()
    val error by vm.error.collectAsState()

    Scaffold(topBar = {
        TopAppBar(title = { Text("提交") }, navigationIcon = { TextButton(onClick = onBack) { Text("返回") } })
    }) { pad ->
        Column(Modifier.padding(pad).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { vm.selectAll() }) { Text("全选") }
                TextButton(onClick = { vm.selectNone() }) { Text("全不选") }
                Spacer(Modifier.weight(1f))
                Text("已选 ${selected.size}/${files.size}", style = MaterialTheme.typography.labelMedium)
            }
            if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            LazyColumn(Modifier.weight(1f)) {
                items(files, key = { it.path }) { f ->
                    FileRow(f, checked = f.path in selected, onToggle = { vm.toggle(f.path) })
                }
            }
            OutlinedTextField(
                value = message, onValueChange = { vm.setMessage(it) },
                label = { Text("提交信息") }, minLines = 3, modifier = Modifier.fillMaxWidth(),
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("提交后自动推送", Modifier.weight(1f))
                Switch(checked = autoPush, onCheckedChange = { vm.setAutoPush(it) })
            }
            if (error != null) {
                Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Button(
                onClick = { vm.commit(onDone = onBack) },
                enabled = !busy && selected.isNotEmpty() && message.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            ) { Text("提交") }
            Spacer(Modifier.height(8.dp))
        }
    }
}
