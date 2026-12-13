package me.weishu.kernelsu.ui.component.dialog

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.dialog.CouiDialogActionStyle
import com.itos.coui.dialog.Dialog
import com.itos.coui.menu.rememberCouiWindowBackdrop
import me.weishu.kernelsu.ui.component.coui.couiWindowMaterial
import me.weishu.kernelsu.data.registry.RegistryUrls
import me.weishu.kernelsu.ui.component.markdown.MarkdownContent

@Composable
internal fun ConfirmDialogCoui(
    visuals: ConfirmDialogVisuals,
    confirm: () -> Unit,
    dismiss: () -> Unit,
    showDialog: MutableState<Boolean>,
) {
    fun finish(action: () -> Unit) {
        if (!showDialog.value) return
        showDialog.value = false
        action()
    }
    val richText = visuals.isMarkdown || visuals.isRestricted || visuals.isHtml
    Dialog(
        backdrop = rememberCouiWindowBackdrop(),
        material = couiWindowMaterial(),
        visible = showDialog.value,
        title = visuals.title.takeIf { it.isNotBlank() },
        message = visuals.content?.takeUnless { richText },
        onDismissRequest = { finish(dismiss) },
        dismissAction = CouiDialogAction(
            visuals.dismiss ?: stringResource(android.R.string.cancel), { finish(dismiss) },
        ),
        confirmAction = CouiDialogAction(
            visuals.confirm ?: stringResource(android.R.string.ok), { finish(confirm) },
            style = CouiDialogActionStyle.Primary,
        ),
    ) {
        val content = visuals.content
        if (richText && content != null) {
            Box(Modifier.fillMaxWidth().heightIn(max = LocalConfiguration.current.screenHeightDp.dp * 0.55f)) {
                MarkdownContent(
                    content = content,
                    isMarkdown = !visuals.isHtml,
                    restrictedBaseUrl = RegistryUrls.DEFAULT_BASE_URL.takeIf { visuals.isRestricted || visuals.isHtml },
                )
            }
        }
    }
}
