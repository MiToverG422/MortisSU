package me.weishu.kernelsu.ui.component.coui

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.dialog.CouiDialogDefaults
import com.itos.coui.dialog.CouiDialogMaterial
import com.itos.coui.dialog.CouiSingleChoiceItem
import com.itos.coui.dialog.Dialog
import com.itos.coui.dialog.SingleChoiceDialog
import com.itos.coui.effect.couiButtonFeedback
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Item
import com.itos.coui.menu.rememberCouiWindowBackdrop
import com.itos.coui.radiobutton.RadioButton
import com.itos.coui.shape.CouiShape
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiTheme
import me.weishu.kernelsu.ui.theme.LocalCardCornerRadius

@Composable
internal fun <T : Any> CouiChoiceDialog(
    visible: Boolean,
    title: String,
    items: List<CouiSingleChoiceItem<T>>,
    selectedValue: T?,
    onItemSelected: (T) -> Unit,
    onDismissRequest: () -> Unit,
    actionRows: List<List<CouiDialogAction>> = emptyList(),
) {
    val radius = LocalCardCornerRadius.current
    if (radius == null) {
        SingleChoiceDialog(visible = visible, title = title, items = items, selectedValue = selectedValue,
            onItemSelected = onItemSelected, onDismissRequest = onDismissRequest, actionRows = actionRows)
        return
    }

    // Kit 17.0 exposes a configurable surface on Dialog, but not on SingleChoiceDialog.
    val backdrop = rememberCouiWindowBackdrop()
    val dark = CouiTheme.isDark
    Dialog(
        visible = visible,
        title = title,
        onDismissRequest = onDismissRequest,
        shape = CouiShape(radius, (CouiDialogDefaults.shape as CouiShape).cornerWeight),
        backdrop = backdrop,
        material = if (backdrop != null && CouiDialogDefaults.isMaterialSupported()) CouiDialogDefaults.material(dark) else null,
        properties = DialogProperties(usePlatformDefaultWidth = false, windowTitle = title),
        actionRows = actionRows.ifEmpty {
            listOf(listOf(CouiDialogAction(stringResource(android.R.string.cancel), onDismissRequest)))
        },
    ) {
        Column(Modifier.selectableGroup()) {
            items.forEachIndexed { index, item ->
                key(item.value) {
                    val selected = item.value == selectedValue
                    val enabled = visible && item.enabled
                    val interactions = remember { MutableInteractionSource() }
                    Item(
                        modifier = Modifier.heightIn(min = 60.dp)
                            .couiButtonFeedback(dark, interactions, enabled, list = true)
                            .selectable(selected, interactions, null, enabled, Role.RadioButton) {
                                if (enabled) onItemSelected(item.value)
                            },
                        enabled = item.enabled,
                        icon = item.icon,
                        contentPadding = PaddingValues(horizontal = CouiDialogDefaults.contentPadding, vertical = 8.dp),
                        trailing = {
                            RadioButton(selected = selected, enabled = item.enabled, modifier = Modifier.padding(start = 16.dp))
                        },
                    ) { Text(text = item.text, kind = CouiTextKind.ItemTitle) }
                    if (index < items.lastIndex) Divider(Modifier.padding(horizontal = CouiDialogDefaults.contentPadding))
                }
            }
        }
    }
}

@Composable
internal fun couiWindowMaterial(): CouiDialogMaterial? =
    if (CouiDialogDefaults.isMaterialSupported() && rememberCouiWindowBackdrop() != null) {
        CouiDialogDefaults.material(CouiTheme.isDark)
    } else null
