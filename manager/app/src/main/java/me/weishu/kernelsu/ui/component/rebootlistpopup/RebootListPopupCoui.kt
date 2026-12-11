package me.weishu.kernelsu.ui.component.rebootlistpopup

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.itos.coui.menu.CouiMenuItem
import com.itos.coui.menu.Menu
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.KsuIsValid
import me.weishu.kernelsu.ui.component.coui.CouiIconButton

@Composable
internal fun RebootListPopupCoui() {
    KsuIsValid {
        var open by remember { mutableStateOf(false) }
        val reboot = rememberRebootAction()
        Box {
            CouiIconButton(Icons.Filled.PowerSettingsNew, stringResource(R.string.reboot), { open = true })
            Menu(
                expanded = open,
                onDismissRequest = { open = false },
                items = getRebootListOption().map { CouiMenuItem(it.reason, stringResource(it.labelRes)) },
                onItemClick = {
                    if (open) {
                        open = false
                        reboot(it.value)
                    }
                },
            )
        }
    }
}
