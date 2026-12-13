package com.klakstun.termuxgit

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.klakstun.termuxgit.ui.screen.PushScreen
import com.klakstun.termuxgit.ui.screen.SettingsScreen
import com.klakstun.termuxgit.ui.screen.ToolboxScreen

/**
 * 底部三个选项卡：推送 / 工具箱 / 设置。
 * 页面切换用 Crossfade，时长 300ms（取自需求文档；我没能在 m3.material.io 上核实这个数值）。
 * imePadding：键盘弹出时整个 Scaffold（含底栏）上移，输入框不被挡住。
 */
@Composable
fun TermuxGitApp() {
    var tab by rememberSaveable { mutableStateOf(Tab.Push) }

    Scaffold(
        modifier = Modifier.imePadding(),
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = tab == Tab.Push, onClick = { tab = Tab.Push },
                    icon = { Icon(Icons.Default.Upload, null) }, label = { Text("推送") },
                )
                NavigationBarItem(
                    selected = tab == Tab.Toolbox, onClick = { tab = Tab.Toolbox },
                    icon = { Icon(Icons.Default.Build, null) }, label = { Text("工具箱") },
                )
                NavigationBarItem(
                    selected = tab == Tab.Settings, onClick = { tab = Tab.Settings },
                    icon = { Icon(Icons.Default.Settings, null) }, label = { Text("设置") },
                )
            }
        },
    ) { padding ->
        // enableEdgeToEdge 后内容会延伸到状态栏下面，这里补上状态栏高度
        Box(Modifier.padding(padding).statusBarsPadding()) {
            Crossfade(targetState = tab, animationSpec = tween(300), label = "tab") { t ->
                when (t) {
                    Tab.Push -> PushScreen()
                    Tab.Toolbox -> ToolboxScreen()
                    Tab.Settings -> SettingsScreen()
                }
            }
        }
    }
}
