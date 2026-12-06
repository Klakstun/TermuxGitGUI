package com.example.termuxgit

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.termuxgit.ui.screen.CommitScreen
import com.example.termuxgit.ui.screen.HomeScreen
import com.example.termuxgit.ui.screen.SettingsScreen
import com.example.termuxgit.ui.screen.SetupScreen
import com.example.termuxgit.viewmodel.MainViewModel

/** 导航根：setup → home → commit / settings。MainViewModel 挂在 Activity 上，各页共享。 */
@Composable
fun TermuxGitApp() {
    val nav = rememberNavController()
    val vm: MainViewModel = viewModel()
    NavHost(navController = nav, startDestination = "setup") {
        composable("setup") {
            SetupScreen(vm) {
                nav.navigate("home") { popUpTo("setup") { inclusive = true } }
            }
        }
        composable("home") {
            HomeScreen(vm, onCommit = { nav.navigate("commit") }, onSettings = { nav.navigate("settings") })
        }
        composable("commit") {
            // CommitViewModel 随该导航条目创建，每次进入重新读取文件列表
            CommitScreen(onBack = { nav.popBackStack() })
        }
        composable("settings") {
            SettingsScreen(vm, onBack = { nav.popBackStack() })
        }
    }
}
