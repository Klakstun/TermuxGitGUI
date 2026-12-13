@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)

package com.klakstun.termuxgit.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import com.klakstun.termuxgit.data.GitCard

/**
 * 一条 git 命令 = 一张卡片。
 * 整张卡片可点：点卡片内任何空白处，焦点落到第一个空位并弹出键盘。
 */
@Composable
fun CommandCard(
    card: GitCard,
    valueOf: (String) -> String,
    onValueChange: (String, String) -> Unit,
    canSend: Boolean,
    onSend: () -> Unit,
) {
    val requesters = remember(card.id) { card.fields.map { FocusRequester() } }
    val keyboard = LocalSoftwareKeyboardController.current

    Card(
        onClick = {
            if (requesters.isNotEmpty()) {
                requesters.first().requestFocus()
                keyboard?.show()
            }
        },
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(card.title, style = MaterialTheme.typography.titleMedium)
            card.fields.forEachIndexed { i, f ->
                OutlinedTextField(
                    value = valueOf(f.key),
                    onValueChange = { onValueChange(f.key, it) },
                    label = { Text(f.label) },
                    placeholder = { Text(f.placeholder) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().focusRequester(requesters[i]),
                )
            }
            Button(
                onClick = onSend,
                enabled = canSend,
                modifier = Modifier.align(Alignment.End),
            ) { Text("发送") }
        }
    }
}
