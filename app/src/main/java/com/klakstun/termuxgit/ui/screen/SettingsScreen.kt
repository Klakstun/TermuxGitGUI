package com.klakstun.termuxgit.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.klakstun.termuxgit.viewmodel.MainViewModel

@Composable
fun SettingsScreen(vm: MainViewModel = viewModel()) {
    val path by vm.savedPath.collectAsState()

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("设置", style = MaterialTheme.typography.headlineSmall)

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("当前路径", style = MaterialTheme.typography.titleMedium)
                Text(path.ifEmpty { "（未设置）" }, style = MaterialTheme.typography.bodyMedium)
                OutlinedButton(onClick = { vm.clearPath() }, enabled = path.isNotEmpty()) { Text("清空路径") }
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Termux 说明", style = MaterialTheme.typography.titleMedium)
                Text("1. 先安装 Termux，并在里面执行 pkg install git，配置好 git 用户名和邮箱。", style = MaterialTheme.typography.bodyMedium)
                Text("2. 没有 root 时，需要授予本应用「在 Termux 环境中运行命令」权限，并在 Termux 里执行下面这条，然后重启 Termux：", style = MaterialTheme.typography.bodyMedium)
                SelectionContainer {
                    Text(
                        "mkdir -p ~/.termux && echo 'allow-external-apps=true' >> ~/.termux/termux.properties",
                        fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall,
                    )
                }
                Text("3. 有 root 更省事：命令直接经 su 执行，输出会显示在本应用里；没有 root 时输出只在 Termux 窗口里看。项目在 /sdcard 下时，先在 Termux 执行 termux-setup-storage。", style = MaterialTheme.typography.bodyMedium)
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("关于", style = MaterialTheme.typography.titleMedium)
                Text("Termux Git  v1.0", style = MaterialTheme.typography.bodyMedium)
                Text("作者：Klakstun", style = MaterialTheme.typography.bodyMedium)
                Text("许可证：MIT + GAL v1.0", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
