package me.weishu.kernelsu.ui.component.choosekmidialog

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.dialog.CouiDialogActionStyle
import com.itos.coui.dialog.CouiSingleChoiceItem
import com.itos.coui.dialog.Dialog
import com.itos.coui.menu.rememberCouiWindowBackdrop
import me.weishu.kernelsu.ui.component.coui.couiWindowMaterial
import me.weishu.kernelsu.ui.component.coui.CouiChoiceDialog
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.util.getCurrentKmi
import me.weishu.kernelsu.ui.util.getSupportedKmis

@Composable
internal fun ChooseKmiDialogCoui(show: Boolean, onDismissRequest: () -> Unit, onSelected: (String?) -> Unit) {
    if (!show) return
    val kmis by produceState(initialValue = emptyList<String>()) { value = getSupportedKmis() }
    val current by produceState(initialValue = "") { value = getCurrentKmi() }
    var selected by remember(current) { mutableStateOf(current) }
    val title = stringResource(R.string.select_kmi)
    val cancel = CouiDialogAction(stringResource(android.R.string.cancel), onDismissRequest)
    if (kmis.isEmpty()) {
        Dialog(
            backdrop = rememberCouiWindowBackdrop(),
            material = couiWindowMaterial(),
            onDismissRequest = onDismissRequest, title = title, confirmAction = cancel,
        )
    } else {
        CouiChoiceDialog(
            visible = true,
            title = title,
            items = kmis.map { kmi ->
                val label = if (kmi == current) "$kmi · " + stringResource(R.string.current_device_kmi) else kmi
                CouiSingleChoiceItem(kmi, label)
            },
            selectedValue = selected,
            onItemSelected = { selected = it },
            onDismissRequest = onDismissRequest,
            actionRows = listOf(listOf(cancel, CouiDialogAction(
                stringResource(R.string.confirm),
                {
                    onSelected(selected)
                    onDismissRequest()
                },
                enabled = selected in kmis,
                style = CouiDialogActionStyle.Primary,
            ))),
        )
    }
}
