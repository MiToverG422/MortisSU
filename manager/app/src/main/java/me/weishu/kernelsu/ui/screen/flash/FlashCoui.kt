package me.weishu.kernelsu.ui.screen.flash

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.dialog.CouiDialogActionStyle
import com.itos.coui.dialog.Dialog
import com.itos.coui.menu.rememberCouiWindowBackdrop
import me.weishu.kernelsu.ui.component.coui.couiWindowMaterial
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.coui.CouiLogPage

@Composable
internal fun FlashScreenCoui(state: FlashUiState, actions: FlashScreenActions) {
    if (state.showJailbreakWarning) {
        val countdown = rememberJailbreakWarningCountdown(show = true)
        Dialog(
            backdrop = rememberCouiWindowBackdrop(),
            material = couiWindowMaterial(),
            visible = true,
            title = stringResource(android.R.string.dialog_alert_title),
            message = stringResource(R.string.jailbreak_flash_warning),
            onDismissRequest = actions.onDismissJailbreakWarning,
            confirmAction = CouiDialogAction(
                if (countdown > 0) stringResource(R.string.jailbreak_flash_warning_countdown, countdown)
                else stringResource(R.string.install_next),
                actions.onConfirmJailbreakWarning, enabled = countdown == 0,
                style = CouiDialogActionStyle.Primary,
            ),
            dismissAction = CouiDialogAction(stringResource(android.R.string.cancel), actions.onDismissJailbreakWarning),
        )
    }
    val title = when (state.flashingStatus) {
        FlashingStatus.FLASHING -> R.string.flashing
        FlashingStatus.SUCCESS -> R.string.flash_success
        FlashingStatus.FAILED -> R.string.flash_failed
    }
    CouiLogPage(
        title = stringResource(title), text = state.text, onBack = actions.onBack, onSaveLog = actions.onSaveLog,
        actionLabel = if (state.flashingStatus == FlashingStatus.SUCCESS)
            stringResource(if (state.showRebootAction) state.rebootLabelRes else R.string.close) else null,
        onAction = if (state.showRebootAction) actions.onReboot else actions.onClose,
        actionEnabled = !state.actionInProgress,
    )
}
