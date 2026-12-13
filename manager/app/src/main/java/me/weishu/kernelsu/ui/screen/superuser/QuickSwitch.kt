package me.weishu.kernelsu.ui.screen.superuser

import android.widget.Toast
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.weishu.kernelsu.Natives
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.LocalUiMode
import me.weishu.kernelsu.ui.UiMode
import me.weishu.kernelsu.ui.uiFlag
import me.weishu.kernelsu.ui.viewmodel.SuperUserViewModel

internal fun GroupedApps.showQuickSwitch() =
    uiFlag("quick_root") && apps.none { it.special } && (uid >= 2000 || uid == 1000)

@Composable
internal fun QuickSwitch(group: GroupedApps) {
    val vm = viewModel<SuperUserViewModel>()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember(group.uid) { mutableStateOf(false) }
    val toggle: (Boolean) -> Unit = { allow ->
        if (!busy && allow != group.anyAllowSu) {
            busy = true
            scope.launch {
                try {
                    val saved = withContext(Dispatchers.IO) {
                        runCatching {
                            val current = Natives.getAppProfile(group.primary.profileKey, group.uid)
                            Natives.setAppProfile(current.copy(allowSu = allow))
                        }.getOrDefault(false)
                    }
                    if (!saved) Toast.makeText(context, context.getString(
                        R.string.failed_to_update_app_profile, group.primary.label
                    ), Toast.LENGTH_SHORT).show()
                    vm.loadAppList(resort = false).join()
                } finally {
                    busy = false
                }
            }
        }
    }
    when (LocalUiMode.current) {
        UiMode.Material -> me.weishu.kernelsu.ui.component.material.ExpressiveSwitch(checked = group.anyAllowSu, enabled = !busy, onCheckedChange = toggle)
        UiMode.Miuix -> top.yukonga.miuix.kmp.basic.Switch(checked = group.anyAllowSu, enabled = !busy, onCheckedChange = toggle)
        UiMode.Coui -> com.itos.coui.switch.Switch(checked = group.anyAllowSu, enabled = !busy, onCheckedChange = toggle)
    }
}
