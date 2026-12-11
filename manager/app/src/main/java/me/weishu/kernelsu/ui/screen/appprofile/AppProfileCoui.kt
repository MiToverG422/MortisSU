package me.weishu.kernelsu.ui.screen.appprofile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Item
import com.itos.coui.menu.CouiMenuItem
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.AppIconImage
import me.weishu.kernelsu.ui.component.coui.CouiPreferenceChoice
import me.weishu.kernelsu.ui.component.coui.CouiPreferenceGroup
import me.weishu.kernelsu.ui.component.coui.CouiPreferencePage
import me.weishu.kernelsu.ui.component.coui.CouiPreferenceSwitch
import me.weishu.kernelsu.ui.component.coui.CouiToolbarMenu
import me.weishu.kernelsu.ui.component.profile.AppProfileConfig
import me.weishu.kernelsu.ui.component.profile.RootProfileConfig
import me.weishu.kernelsu.ui.component.profile.TemplateConfig
import me.weishu.kernelsu.ui.util.ownerNameForUid

@Composable
internal fun AppProfileScreenCoui(state: AppProfileUiState, actions: AppProfileActions) {
    val app = state.appGroup.primary
    val profile = state.profile
    val userId = state.uid / 100000
    val granted = !app.special && profile.allowSu
    var rootMode by rememberSaveable(profile) {
        mutableStateOf(when {
            profile.rootUseDefault -> Mode.Default
            profile.rootTemplate != null -> Mode.Template
            else -> Mode.Custom
        })
    }
    val mode = if (granted) rootMode else if (profile.nonRootUseDefault) Mode.Default else Mode.Custom
    val modes = if (granted) Mode.entries else listOf(Mode.Default, Mode.Custom)
    CouiPreferencePage(
        title = stringResource(R.string.profile),
        onBack = actions.onBack,
        backContentDescription = stringResource(R.string.superuser),
        actions = {
            if (!state.isUidGroup && !app.isWebViewZygote) {
                CouiToolbarMenu(
                    Icons.Default.MoreVert, stringResource(R.string.settings),
                    listOf(R.string.launch_app, R.string.force_stop_app, R.string.restart_app).map {
                        CouiMenuItem(it, stringResource(it))
                    },
                ) { action ->
                    when (action) {
                        R.string.launch_app -> actions.onLaunchApp(state.packageName, userId)
                        R.string.force_stop_app -> actions.onForceStopApp(state.packageName, userId)
                        R.string.restart_app -> actions.onRestartApp(state.packageName, userId)
                    }
                }
            }
        },
    ) {
        CouiPreferenceGroup {
            val groupSize = stringResource(R.string.group_contains_apps, state.appGroup.apps.size)
            val details = buildList {
                if (state.isUidGroup) {
                    if (state.sharedUserId.isNotBlank()) add(state.sharedUserId)
                    add(groupSize)
                } else {
                    if (!app.special) add("${app.packageInfo.versionName.orEmpty()} (${app.packageInfo.longVersionCode})")
                    add(app.displayIdentifier)
                }
                add(if (userId == 0) "UID ${state.uid}" else "USER $userId · UID ${state.uid % 100000}")
            }
            Item(
                icon = { AppIconImage(packageInfo = app.packageInfo, label = app.label, modifier = Modifier.size(48.dp)) },
                iconSize = 48.dp,
                summary = { Text(text = details.joinToString("\n"), kind = CouiTextKind.ItemSummary) },
            ) {
                Text(text = if (state.isUidGroup) state.appGroup.ownerName ?: ownerNameForUid(app.uid) else app.label,
                    kind = CouiTextKind.ItemTitle)
            }
        }
        CouiPreferenceGroup {
            if (!app.special) {
                CouiPreferenceSwitch(stringResource(R.string.superuser), granted, {
                    actions.onProfileChange(profile.copy(allowSu = it))
                })
                Divider()
            }
            CouiPreferenceChoice(
                title = stringResource(R.string.profile),
                items = modes.map { it.text },
                selectedIndex = modes.indexOf(mode),
                onItemSelected = { index ->
                    val next = modes[index]
                    if (granted) {
                        if (next != Mode.Template) {
                            actions.onProfileChange(profile.copy(rootUseDefault = next == Mode.Default, rootTemplate = null))
                        }
                        rootMode = next
                    } else {
                        actions.onProfileChange(profile.copy(nonRootUseDefault = next == Mode.Default))
                    }
                },
            )
        }
        AnimatedVisibility(granted && mode == Mode.Template) {
            TemplateConfig(profile = profile, onViewTemplate = actions.onViewTemplate, onManageTemplate = actions.onManageTemplate,
                onProfileChange = actions.onProfileChange)
        }
        AnimatedVisibility(granted && mode == Mode.Custom) {
            RootProfileConfig(fixedName = true, profile = profile, onProfileChange = actions.onProfileChange)
        }
        AnimatedVisibility(!granted) {
            AppProfileConfig(fixedName = true, enabled = mode == Mode.Custom, profile = profile, onProfileChange = actions.onProfileChange)
        }
        if (state.isUidGroup) {
            Text(text = stringResource(R.string.app_profile_affects_following_apps), kind = CouiTextKind.GroupTitle,
                modifier = Modifier.padding(start = 28.dp, top = 18.dp))
            CouiPreferenceGroup {
                state.appGroup.apps.forEachIndexed { index, affected ->
                    if (index > 0) Divider()
                    Item(
                        icon = { AppIconImage(packageInfo = affected.packageInfo, label = affected.label, modifier = Modifier.size(36.dp)) },
                        iconSize = 36.dp,
                        summary = { Text(text = affected.displayIdentifier, kind = CouiTextKind.ItemSummary) },
                    ) { Text(text = affected.label, kind = CouiTextKind.ItemTitle) }
                }
            }
        }
    }
}
