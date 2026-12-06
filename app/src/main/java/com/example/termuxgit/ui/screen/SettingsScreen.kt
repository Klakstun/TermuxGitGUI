@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.termuxgit.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.termuxgit.exec.CommandLog
import com.example.termuxgit.ui.component.OutputLog
import com.example.termuxgit.viewmodel.MainViewModel

@Composable
fun SettingsScreen(vm: MainViewModel, onBack: () -> Unit) {
    val path by vm.projectPath.collectAsState()
    val savedRemote by vm.remoteUrl.collectAsState()
    val savedName by vm.userName.collectAsState()
    val savedEmail by vm.userEmail.collectAsState()
    val log by CommandLog.entries.collectAsState()
    // remember(key)：后台读到最新值时，输入框同步刷新
    var remote by remember(savedRemote) { mutableStateOf(savedRemote) }
    var name by remember(savedName) { mutableStateOf(savedName) }
    var email by remember(savedEmail) { mutableStateOf(savedEmail) }

    LaunchedEffect(Unit) { vm.loadSettingsInfo() }

    Scaffold(topBar = {
        TopAppBar(title = { Text("设置") }, navigationIcon = { TextButton(onClick = onBack) { Text("返回") } })
    }) { pad ->
        Column(
            Modifier.padding(pad).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("仓库", style = MaterialTheme.typography.titleMedium)
            Button(onClick = { vm.initRepo() }, enabled = path != null) { Text("初始化仓库（git init）") }
            OutlinedTextField(
                value = remote, onValueChange = { remote = it }, label = { Text("远程地址（origin）") },
                singleLine = true, modifier = Modifier.fillMaxWidth(),
            )
            Button(onClick = { vm.saveRemote(remote) }, enabled = path != null && remote.isNotBlank()) { Text("保存远程") }

            HorizontalDivider()
            Text("Git 用户", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("user.name") },
                singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("user.email") },
                singleLine = true, modifier = Modifier.fillMaxWidth())
            Button(onClick = { vm.saveUser(name, email) }, enabled = name.isNotBlank() && email.isNotBlank()) { Text("保存用户信息") }

            HorizontalDivider()
            OutlinedButton(onClick = { vm.clearPath() }, enabled = path != null) { Text("清除保存的路径") }

            HorizontalDivider()
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("完整 git 输出日志", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                TextButton(onClick = { CommandLog.clear() }) { Text("清空") }
            }
            OutputLog(log, Modifier.fillMaxWidth().height(320.dp))
        }
    }
}
