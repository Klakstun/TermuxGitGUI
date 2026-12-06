@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.termuxgit.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.example.termuxgit.viewmodel.MainViewModel
import com.example.termuxgit.viewmodel.SetupStep

/** 首次启动检测：全部通过后自动进入主界面。 */
@Composable
fun SetupScreen(vm: MainViewModel, onDone: () -> Unit) {
    val steps by vm.steps.collectAsState()
    val done by vm.setupDone.collectAsState()
    LaunchedEffect(Unit) { vm.runSetup() }
    LaunchedEffect(done) { if (done) onDone() }

    Scaffold(topBar = { TopAppBar(title = { Text("环境检测") }) }) { pad ->
        Column(
            Modifier.padding(pad).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            steps.forEach { StepCard(it) }
            Button(onClick = { vm.runSetup() }) { Text("重新检测") }
        }
    }
}

@Composable
private fun StepCard(step: SetupStep) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val (mark, color) = when (step.passed) {
                    true -> "✔" to MaterialTheme.colorScheme.primary
                    false -> "✘" to MaterialTheme.colorScheme.error
                    null -> "…" to MaterialTheme.colorScheme.outline
                }
                Text(mark, color = color, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.width(12.dp))
                Text(step.title, style = MaterialTheme.typography.titleMedium)
            }
            if (step.passed == false) {
                // 可长按选中复制的命令
                SelectionContainer {
                    Text(step.hint, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
