package com.example.termuxgit.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.termuxgit.exec.LogEntry
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** 命令输出日志。自带滚动，高度由调用方的 modifier 决定。 */
@Composable
fun OutputLog(entries: List<LogEntry>, modifier: Modifier = Modifier) {
    val fmt = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }
    Surface(modifier = modifier, tonalElevation = 2.dp, shape = MaterialTheme.shapes.medium) {
        if (entries.isEmpty()) {
            Text("暂无输出", Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall)
        } else SelectionContainer {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(12.dp)) {
                entries.forEach { e ->
                    Text(
                        "[${fmt.format(Date(e.time))}] $ ${e.command}",
                        fontFamily = FontFamily.Monospace, fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    val body = e.result.text.ifBlank { "（无输出）" }
                    Text(
                        "(exit ${e.result.code}) $body",
                        fontFamily = FontFamily.Monospace, fontSize = 11.sp,
                        color = if (e.result.ok) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }
            }
        }
    }
}
