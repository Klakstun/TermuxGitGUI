package com.klakstun.termuxgit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.klakstun.termuxgit.ui.theme.TermuxGitTheme

/** 三个页面用一个 enum 状态切换，不引入 Navigation。 */
enum class Tab { Push, Toolbox, Settings }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TermuxGitTheme {
                TermuxGitApp()
            }
        }
    }
}
