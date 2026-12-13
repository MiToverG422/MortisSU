package me.weishu.kernelsu.ui.screen.settings

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import com.itos.coui.layout.Divider
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.coui.CouiPreferenceChoice
import me.weishu.kernelsu.ui.component.coui.CouiPreferenceGroup
import me.weishu.kernelsu.ui.component.coui.CouiPreferenceLink
import me.weishu.kernelsu.ui.component.coui.CouiPreferencePage
import me.weishu.kernelsu.ui.component.coui.CouiPreferenceSwitch
import me.weishu.kernelsu.ui.component.uninstalldialog.UninstallDialog

@Composable
internal fun SettingPagerCoui(
    uiState: SettingsUiState,
    actions: SettingsScreenActions,
    bottomInnerPadding: Dp,
    section: SettingsSection?,
    showKernelSettings: Boolean,
) {
    CouiPreferencePage(
        title = stringResource(section?.title ?: R.string.settings),
        bottomInnerPadding = bottomInnerPadding,
        onBack = actions.onBack.takeIf { section != null },
        backContentDescription = stringResource(R.string.settings),
    ) {
        when (section) {
            null -> SettingsOverviewCoui(actions, showKernelSettings, uiState.isLkmMode)
            SettingsSection.Permissions -> if (showKernelSettings) PermissionsCoui(uiState, actions)
            SettingsSection.Modules -> if (showKernelSettings) ModulesCoui(uiState, actions)
            SettingsSection.Mount -> MountSettings()
            SettingsSection.System -> SystemCoui(uiState, actions, showKernelSettings)
        }
    }
}

@Composable
private fun SettingsOverviewCoui(actions: SettingsScreenActions, showKernelSettings: Boolean, isLkm: Boolean) {
    var showSendLog by rememberSaveable { mutableStateOf(false) }
    CouiPreferenceGroup {
        CouiPreferenceLink(
            title = stringResource(R.string.settings_theme),
            summary = stringResource(R.string.settings_theme_summary),
            icon = Icons.Filled.Palette,
            onClick = actions.onOpenTheme,
        )
    }
    if (showKernelSettings || isLkm) {
        CouiPreferenceGroup {
            val sections = if (showKernelSettings) SettingsSection.overview else listOf(SettingsSection.System)
            sections.forEachIndexed { index, section ->
                if (index > 0) Divider()
                val icon = when (section) {
                    SettingsSection.Permissions -> Icons.Filled.AdminPanelSettings
                    SettingsSection.Mount -> Icons.Outlined.Layers
                    SettingsSection.Modules -> Icons.Filled.Extension
                    SettingsSection.System -> Icons.Filled.Build
                }
                CouiPreferenceLink(stringResource(section.title), stringResource(section.summary), icon) {
                    actions.onOpenSection(section)
                }
            }
        }
    }
    CouiPreferenceGroup {
        CouiPreferenceLink(stringResource(R.string.send_log), icon = Icons.Filled.BugReport) { showSendLog = true }
        Divider()
        CouiPreferenceLink(stringResource(R.string.about), icon = Icons.Filled.Info, onClick = actions.onOpenAbout)
    }
    SendLogDialogCoui(showSendLog, onDismiss = { showSendLog = false })
}

@Composable
private fun PermissionsCoui(uiState: SettingsUiState, actions: SettingsScreenActions) {
    CouiPreferenceGroup {
        CouiPreferenceLink(
            stringResource(R.string.settings_profile_template), stringResource(R.string.settings_profile_template_summary),
            onClick = actions.onOpenProfileTemplate,
        )
    }
    CouiPreferenceGroup {
        CouiPreferenceChoice(
            title = stringResource(R.string.settings_sucompat),
            items = listOf(
                stringResource(R.string.settings_mode_enable_by_default),
                stringResource(R.string.settings_mode_disable_until_reboot),
                stringResource(R.string.settings_mode_disable_always),
            ),
            selectedIndex = uiState.suCompatMode,
            onItemSelected = actions.onSetSuCompatMode,
            summary = settingsFeatureSummary(uiState.suCompatStatus, R.string.settings_sucompat_summary),
            enabled = uiState.suCompatStatus == "supported",
        )
        Divider()
        CouiPreferenceSwitch(
            stringResource(R.string.settings_selinux_hide), uiState.isSelinuxHideEnabled, actions.onSetSelinuxHideEnabled,
            settingsFeatureSummary(uiState.selinuxHideStatus, R.string.settings_selinux_hide_summary),
            enabled = uiState.selinuxHideStatus == "supported",
        )
        Divider()
        CouiPreferenceSwitch(
            stringResource(R.string.settings_sulog), uiState.isSulogEnabled, actions.onSetSulogEnabled,
            settingsFeatureSummary(uiState.sulogStatus, R.string.settings_sulog_summary),
            enabled = uiState.sulogStatus == "supported",
        )
        Divider()
        CouiPreferenceSwitch(
            stringResource(R.string.settings_adb_root), uiState.isAdbRootEnabled, actions.onSetAdbRootEnabled,
            settingsFeatureSummary(uiState.adbRootStatus, R.string.settings_adb_root_summary),
            enabled = uiState.adbRootStatus == "supported",
        )
        Divider()
        CouiPreferenceSwitch(
            stringResource(R.string.settings_shell_su_adb_only), uiState.isShellSuAdbOnlyEnabled,
            actions.onSetShellSuAdbOnlyEnabled,
            settingsFeatureSummary(uiState.shellSuAdbOnlyStatus, R.string.settings_shell_su_adb_only_summary),
            enabled = uiState.shellSuAdbOnlyStatus == "supported",
        )
        Divider()
        CouiPreferenceSwitch(
            stringResource(R.string.settings_avc_spoof), uiState.isAvcSpoofEnabled, actions.onSetAvcSpoofEnabled,
            settingsFeatureSummary(uiState.avcSpoofStatus, R.string.settings_avc_spoof_summary, showForced = false),
            enabled = uiState.avcSpoofStatus == "supported",
        )
    }
}

@Composable
private fun ModulesCoui(uiState: SettingsUiState, actions: SettingsScreenActions) {
    CouiPreferenceGroup {
        CouiPreferenceLink(stringResource(R.string.mount_backend), stringResource(R.string.mount_link_summary),
            icon = Icons.Outlined.Layers, onClick = { actions.onOpenSection(SettingsSection.Mount) })
    }
    CouiPreferenceGroup {
        CouiPreferenceSwitch(
            stringResource(R.string.settings_module_check_update), uiState.checkModuleUpdate,
            actions.onSetCheckModuleUpdate, stringResource(R.string.settings_check_update_summary),
        )
        Divider()
        CouiPreferenceSwitch(
            stringResource(R.string.settings_kernel_umount), uiState.isKernelUmountEnabled, actions.onSetKernelUmountEnabled,
            settingsFeatureSummary(uiState.kernelUmountStatus, R.string.settings_kernel_umount_summary),
            enabled = uiState.kernelUmountStatus == "supported",
        )
        Divider()
        CouiPreferenceSwitch(
            stringResource(R.string.settings_umount_modules_default), uiState.isDefaultUmountModules,
            actions.onSetDefaultUmountModules, stringResource(R.string.settings_umount_modules_default_summary),
        )
        Divider()
        CouiPreferenceSwitch(
            stringResource(R.string.enable_web_debugging), uiState.enableWebDebugging, actions.onSetEnableWebDebugging,
            stringResource(R.string.enable_web_debugging_summary),
        )
    }
    if (uiState.isToolkitInstalled) {
        CouiPreferenceGroup {
            CouiPreferenceLink(
                stringResource(R.string.settings_kernelsu_toolkit), stringResource(R.string.settings_kernelsu_toolkit_summary),
            ) { actions.onOpenWebUi("ksu_toolkit", "KernelSU Toolkit") }
        }
    }
}

@Composable
private fun SystemCoui(uiState: SettingsUiState, actions: SettingsScreenActions, showKernelSettings: Boolean) {
    if (showKernelSettings) {
        CouiPreferenceGroup {
            CouiPreferenceSwitch(
                stringResource(R.string.settings_soft_reboot), uiState.isLateLoadMode || uiState.useSoftReboot,
                actions.onSetUseSoftReboot, stringResource(R.string.settings_soft_reboot_summary),
                enabled = !uiState.isLateLoadMode,
            )
            Divider()
            CouiPreferenceSwitch(
                stringResource(R.string.settings_auto_jailbreak), uiState.autoJailbreak, actions.onSetAutoJailbreak,
                stringResource(R.string.settings_auto_jailbreak_summary), enabled = uiState.isLateLoadMode,
            )
        }
    }
    if (uiState.isLkmMode) {
        var showUninstall by rememberSaveable { mutableStateOf(false) }
        CouiPreferenceGroup {
            CouiPreferenceLink(stringResource(R.string.settings_uninstall), enabled = !uiState.isLateLoadMode) {
                showUninstall = true
            }
        }
        UninstallDialog(showUninstall, onDismissRequest = { showUninstall = false })
    }
}
