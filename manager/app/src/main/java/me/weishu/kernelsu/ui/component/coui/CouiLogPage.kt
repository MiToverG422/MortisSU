package me.weishu.kernelsu.ui.component.coui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.itos.coui.button.Button
import com.itos.coui.button.CouiButtonStyle
import com.itos.coui.layout.Scaffold
import com.itos.coui.theme.CouiTheme
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.KeyEventBlocker

@Composable
internal fun CouiLogPage(
    title: String,
    text: String,
    onBack: () -> Unit,
    onSaveLog: () -> Unit,
    actionLabel: String?,
    onAction: () -> Unit,
    actionEnabled: Boolean = true,
    notice: @Composable () -> Unit = {},
) {
    val scroll = rememberScrollState()
    LaunchedEffect(scroll.maxValue) {
        if (scroll.maxValue != Int.MAX_VALUE) scroll.scrollTo(scroll.maxValue)
    }
    KeyEventBlocker { it.key == Key.VolumeDown || it.key == Key.VolumeUp }
    Scaffold(
        topBar = {
            CouiLargeTopBar(title, onBack = onBack) {
                CouiIconButton(Icons.Filled.Save, stringResource(R.string.save_log), onSaveLog)
            }
        },
        bottomBar = {
            if (actionLabel != null) {
                Button(
                    modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp),
                    text = actionLabel,
                    onClick = onAction,
                    enabled = actionEnabled,
                    style = CouiButtonStyle.Primary,
                )
            }
        },
    ) { insets ->
        Column(Modifier.fillMaxSize().padding(insets).consumeWindowInsets(insets)
            .verticalScroll(scroll).padding(16.dp)) {
            BasicText(text, style = CouiTheme.typography.body.copy(
                fontFamily = FontFamily.Monospace, fontSize = 13.sp,
                lineHeight = 18.sp, color = CouiTheme.colorScheme.onSurface,
            ))
            notice()
        }
    }
}
