package com.klakstun.termuxgit.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 命令输出：等宽字体、深色背景、可滚动、可选中复制，最多显示最后 400 行。原样显示，不处理内容。 */
@Composable
fun OutputBox(text: String, modifier: Modifier = Modifier, maxHeight: Dp = 360.dp) {
    if (text.isEmpty()) return
    val shown = text.lines().takeLast(400).joinToString("\n")
    Surface(
        color = Color(0xFF1C1D21),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(Modifier.heightIn(max = maxHeight).verticalScroll(rememberScrollState())) {
            SelectionContainer {
                Text(
                    shown,
                    color = Color(0xFFE3E2E6),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
    }
}
