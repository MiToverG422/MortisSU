package me.weishu.kernelsu.ui.screen.executemoduleaction

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.itos.coui.layout.Item
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiColor
import com.itos.coui.theme.CouiTheme
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.coui.CouiLogPage

@Composable
internal fun ExecuteModuleActionScreenCoui(state: ExecuteModuleActionUiState, actions: ExecuteModuleActionScreenActions) {
    BackHandler(enabled = !state.isComplete) {}
    CouiLogPage(
        title = state.title ?: stringResource(R.string.action), text = state.text,
        onBack = actions.onBack, onSaveLog = actions.onSaveLog,
        actionLabel = if (state.isComplete) stringResource(R.string.close) else null, onAction = actions.onClose,
    ) {
        state.resultNotice?.let { notice ->
            val color = when (notice.kind) {
                ActionResultKind.SUCCESS -> CouiTheme.colorScheme.accentOnSurface
                ActionResultKind.NOT_APPLICABLE -> CouiTheme.colorScheme.onSurfaceVariant
                ActionResultKind.FAILURE -> if (CouiTheme.isDark) CouiColor.Night.RED else CouiColor.Day.RED
            }
            Item { Text(text = notice.text, kind = CouiTextKind.ItemTitle, color = color) }
        }
    }
}
