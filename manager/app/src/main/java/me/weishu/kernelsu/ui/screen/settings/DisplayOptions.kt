package me.weishu.kernelsu.ui.screen.settings

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.itos.coui.layout.Divider
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.*
import me.weishu.kernelsu.ui.component.coui.CouiPreferenceGroup
import me.weishu.kernelsu.ui.component.coui.CouiPreferenceSwitch
import me.weishu.kernelsu.ui.component.material.SegmentedColumn
import me.weishu.kernelsu.ui.component.material.SegmentedSwitchItem
import me.weishu.kernelsu.ui.component.miuix.Card
import top.yukonga.miuix.kmp.preference.SwitchPreference

@Composable
internal fun DisplayOptions() {
    val home = listOf(
        "hide_support" to R.string.home_support_title,
        "hide_learn" to R.string.home_learn_kernelsu,
        "hide_selinux" to R.string.home_selinux_status,
        "hide_seccomp" to R.string.home_seccomp_status,
        "hide_metamodule" to R.string.home_mount_implementation,
        "hide_zygisk" to R.string.home_zygisk_implementation,
        "hide_fingerprint" to R.string.home_fingerprint,
    ).map { (key, label) -> key to stringResource(R.string.hide_item, stringResource(label)) }
    DisplayGroup(R.string.home, home)
    DisplayGroup(R.string.superuser, listOf("quick_root" to stringResource(R.string.quick_root)))
    DisplayGroup(R.string.module, listOf(
        "icon_actions" to stringResource(R.string.icon_actions),
        "collapse_module_actions" to stringResource(R.string.collapse_module_actions),
    ))
}

@Composable
private fun DisplayGroup(title: Int, rows: List<Pair<String, String>>) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp)) {
        MountText(stringResource(title), true)
    }
    when (LocalUiMode.current) {
        UiMode.Material -> SegmentedColumn(Modifier.padding(horizontal = 16.dp)) {
            rows.forEach { (key, label) ->
                item(key = key) {
                    SegmentedSwitchItem(title = label, checked = uiFlag(key)) { setUiFlag(key, it) }
                }
            }
        }
        UiMode.Miuix -> Card(Modifier.fillMaxWidth()) {
            rows.forEach { (key, label) ->
                SwitchPreference(title = label, checked = uiFlag(key), onCheckedChange = { setUiFlag(key, it) })
            }
        }
        UiMode.Coui -> CouiPreferenceGroup {
            rows.forEachIndexed { index, (key, label) ->
                if (index > 0) Divider()
                CouiPreferenceSwitch(label, uiFlag(key), { setUiFlag(key, it) })
            }
        }
    }
}
