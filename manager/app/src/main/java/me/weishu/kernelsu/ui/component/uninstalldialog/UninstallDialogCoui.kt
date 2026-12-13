package me.weishu.kernelsu.ui.component.uninstalldialog

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.dialog.CouiDialogActionStyle
import com.itos.coui.dialog.Dialog
import com.itos.coui.menu.rememberCouiWindowBackdrop
import me.weishu.kernelsu.ui.component.coui.couiWindowMaterial
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Item
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.navigation3.LocalNavigator
import me.weishu.kernelsu.ui.navigation3.Route
import me.weishu.kernelsu.ui.screen.flash.FlashIt
import me.weishu.kernelsu.ui.screen.flash.UninstallType

@Composable
internal fun UninstallDialogCoui(show: Boolean, onDismissRequest: () -> Unit) {
    if (!show) return
    val navigator = LocalNavigator.current
    var choice by rememberSaveable { mutableStateOf<UninstallType?>(null) }
    val selected = choice
    if (selected == null) {
        Dialog(
            backdrop = rememberCouiWindowBackdrop(),
            material = couiWindowMaterial(),
            onDismissRequest = onDismissRequest,
            title = stringResource(R.string.settings_uninstall),
            confirmAction = CouiDialogAction(stringResource(android.R.string.cancel), onDismissRequest),
        ) {
            listOf(UninstallType.PERMANENT, UninstallType.RESTORE_STOCK_IMAGE).forEachIndexed { index, type ->
                if (index > 0) Divider()
                Item(
                    onClick = { choice = type },
                    summary = { Text(text = stringResource(type.message), kind = CouiTextKind.ItemSummary) },
                ) {
                    Text(text = stringResource(type.title), kind = CouiTextKind.ItemTitle)
                }
            }
        }
    } else {
        Dialog(
            backdrop = rememberCouiWindowBackdrop(),
            material = couiWindowMaterial(),
            title = stringResource(selected.title),
            message = stringResource(selected.message),
            onDismissRequest = { choice = null },
            dismissAction = CouiDialogAction(stringResource(android.R.string.cancel), { choice = null }),
            confirmAction = CouiDialogAction(stringResource(android.R.string.ok), {
                choice = null
                onDismissRequest()
                val operation = when (selected) {
                    UninstallType.PERMANENT -> FlashIt.FlashUninstall
                    UninstallType.RESTORE_STOCK_IMAGE -> FlashIt.FlashRestore
                    else -> return@CouiDialogAction
                }
                navigator.push(Route.Flash(operation))
            }, style = CouiDialogActionStyle.Primary),
        )
    }
}
