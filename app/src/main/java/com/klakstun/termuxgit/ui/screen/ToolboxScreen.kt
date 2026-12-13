package com.klakstun.termuxgit.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.klakstun.termuxgit.data.DefaultCards
import com.klakstun.termuxgit.ui.component.CommandCard
import com.klakstun.termuxgit.ui.component.ErrorBox
import com.klakstun.termuxgit.ui.component.OutputBox
import com.klakstun.termuxgit.viewmodel.ToolboxViewModel

/** 工具箱：卡片列表在上，输出区固定在下方，发送后不用滚动就能看到结果。命令在「推送」页保存的路径下执行。 */
@Composable
fun ToolboxScreen(vm: ToolboxViewModel = viewModel()) {
    val output by vm.output.collectAsState()
    val failed by vm.failed.collectAsState()
    val running by vm.running.collectAsState()

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Git 工具箱", style = MaterialTheme.typography.headlineSmall)
            if (running) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
        }
        LazyColumn(
            Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(DefaultCards.list, key = { it.id }) { card ->
                CommandCard(
                    card = card,
                    valueOf = { key -> vm.valueOf(card, key) },
                    onValueChange = { key, v -> vm.setValue(card, key, v) },
                    canSend = !running && vm.canSend(card),
                    onSend = { vm.send(card) },
                )
            }
        }
        if (output.isNotEmpty()) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutputBox(output, maxHeight = 200.dp)
                ErrorBox(visible = failed)
            }
        }
    }
}
