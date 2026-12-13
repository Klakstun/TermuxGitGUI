package com.klakstun.termuxgit.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.klakstun.termuxgit.ui.theme.SoftErrorBg
import com.klakstun.termuxgit.ui.theme.SoftErrorText

/**
 * 报错框：柔和浅红底、深棕红字，位于输出区下方。
 * 只是一个提示条——git 的原始报错一个字都不改，仍然完整显示在上面的输出区里。
 */
@Composable
fun ErrorBox(visible: Boolean, modifier: Modifier = Modifier) {
    AnimatedVisibility(visible = visible, enter = fadeIn() + expandVertically()) {
        Surface(
            color = SoftErrorBg,
            contentColor = SoftErrorText,
            shape = RoundedCornerShape(12.dp),
            modifier = modifier.fillMaxWidth(),
        ) {
            Text(
                "命令没有成功执行，详细信息见上方输出。",
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
