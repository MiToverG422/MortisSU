package me.weishu.kernelsu.ui.webui

import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.dialog.CouiDialogActionStyle
import com.itos.coui.dialog.Dialog
import com.itos.coui.menu.rememberCouiWindowBackdrop
import me.weishu.kernelsu.ui.component.coui.couiWindowMaterial
import com.itos.coui.dialog.InputDialog
import me.weishu.kernelsu.R

@Composable
internal fun HandleWebUIEventCoui(webUIState: WebUIState, fileLauncher: ActivityResultLauncher<Intent>) {
    val confirm = stringResource(R.string.confirm)
    val cancel = stringResource(android.R.string.cancel)
    when (val event = webUIState.uiEvent) {
        is WebUIEvent.ShowAlert -> Dialog(
            backdrop = rememberCouiWindowBackdrop(),
            material = couiWindowMaterial(),
            visible = true, message = event.message, onDismissRequest = webUIState::onAlertResult,
            confirmAction = CouiDialogAction(confirm, webUIState::onAlertResult, style = CouiDialogActionStyle.Primary),
        )
        is WebUIEvent.ShowConfirm -> Dialog(
            backdrop = rememberCouiWindowBackdrop(),
            material = couiWindowMaterial(),
            visible = true, message = event.message, onDismissRequest = { webUIState.onConfirmResult(false) },
            confirmAction = CouiDialogAction(confirm, { webUIState.onConfirmResult(true) }, style = CouiDialogActionStyle.Primary),
            dismissAction = CouiDialogAction(cancel, { webUIState.onConfirmResult(false) }),
        )
        is WebUIEvent.ShowPrompt -> {
            val input = remember(event) { TextFieldState(event.defaultValue) }
            InputDialog(
                backdrop = rememberCouiWindowBackdrop(),
                material = couiWindowMaterial(),
                visible = true, title = event.message, state = input,
                onDismissRequest = { webUIState.onPromptResult(null) },
                confirmAction = CouiDialogAction(confirm, { webUIState.onPromptResult(input.text.toString()) },
                    style = CouiDialogActionStyle.Primary),
                dismissAction = CouiDialogAction(cancel, { webUIState.onPromptResult(null) }),
            )
        }
        is WebUIEvent.ShowFileChooser -> LaunchedEffect(event) {
            try {
                fileLauncher.launch(event.intent)
            } catch (_: Exception) {
                webUIState.onFileChooserResult(null)
            }
        }
        else -> Unit
    }
}
