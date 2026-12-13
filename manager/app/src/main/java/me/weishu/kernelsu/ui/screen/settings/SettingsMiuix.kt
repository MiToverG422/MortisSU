package me.weishu.kernelsu.ui.screen.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.bottombar.LocalRailTitleAlpha
import me.weishu.kernelsu.ui.component.bottombar.miuixPageHorizontalInsets
import me.weishu.kernelsu.ui.component.bottombar.miuixPageTopBarInsets
import me.weishu.kernelsu.ui.component.dialog.rememberLoadingDialog
import me.weishu.kernelsu.ui.component.miuix.Card
import me.weishu.kernelsu.ui.component.miuix.GlassDropdownPreference
import me.weishu.kernelsu.ui.component.miuix.SendLogDialog
import me.weishu.kernelsu.ui.component.uninstalldialog.UninstallDialog
import me.weishu.kernelsu.ui.theme.LocalEnableBlur
import me.weishu.kernelsu.ui.util.LocalPageBackdrop
import me.weishu.kernelsu.ui.util.overScrollTopAppBar
import me.weishu.kernelsu.ui.util.rememberBlurBackdrop
import me.weishu.kernelsu.ui.util.shouldShowSplitPane
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.ChevronBackward
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme
import top.yukonga.miuix.kmp.utils.scrollEndHaptic

/**
 * @author weishu
 * @date 2023/1/1.
 */
@Composable
internal fun SettingPagerMiuix(
    uiState: SettingsUiState,
    actions: SettingsScreenActions,
    bottomInnerPadding: Dp,
    section: SettingsSection? = null,
    showKernelSettings: Boolean,
) {
    val scrollBehavior = MiuixScrollBehavior()
    val backdrop = rememberBlurBackdrop(LocalEnableBlur.current)

    Scaffold(
        topBar = {
            GlassTopAppBar(
                expandable = !shouldShowSplitPane(),
                titleAlpha = LocalRailTitleAlpha.current,
                contentModifier = Modifier.miuixPageTopBarInsets(),
                defaultWindowInsetsPadding = false,
                backdrop = backdrop,
                progressiveBlur = true,
                title = stringResource(section?.title ?: R.string.settings),
                navigationIcon = {
                    if (section != null) {
                        GlassIconButton(onClick = actions.onBack) {
                            val layoutDirection = LocalLayoutDirection.current
                            Icon(
                                modifier = Modifier.size(28.dp).graphicsLayer {
                                    if (layoutDirection == LayoutDirection.Rtl) scaleX = -1f
                                },
                                imageVector = MiuixIcons.Symbol.ChevronBackward.toImageVector(),
                                contentDescription = stringResource(R.string.settings),
                                tint = colorScheme.onBackground,
                            )
                        }
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        popupHost = { },
        contentWindowInsets = miuixPageHorizontalInsets(),
    ) { innerPadding ->
        Box(modifier = if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier) {
            LazyColumn(
                modifier = Modifier
                    .focusRestorer()
                    .fillMaxHeight()
                    .scrollEndHaptic()
                    .overScrollTopAppBar(scrollBehavior)
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
                    .padding(horizontal = 12.dp),
                contentPadding = innerPadding,
                overscrollEffect = null,
            ) {
                when (section) {
                    null -> {
                        item { SettingsHomeMiuix(actions, showKernelSettings, uiState.isLkmMode) }
                        item { SettingsSupportMiuix(actions) }
                    }
                    SettingsSection.Permissions -> if (showKernelSettings) {
                        item { PermissionSettingsMiuix(uiState, actions) }
                    }
                    SettingsSection.Modules -> if (showKernelSettings) {
                        item { ModuleSettingsMiuix(uiState, actions) }
                    }
                    SettingsSection.Mount -> item { MountSettings() }
                    SettingsSection.System -> item { SystemSettingsMiuix(uiState, actions, showKernelSettings) }
                }
                item { Spacer(Modifier.height(bottomInnerPadding)) }
            }
        }
    }
}

@Composable
private fun SettingsHomeMiuix(
    actions: SettingsScreenActions,
    showKernelSettings: Boolean,
    isLkmMode: Boolean,
) {
    Card(modifier = Modifier.padding(top = 12.dp).fillMaxWidth()) {
        ArrowPreference(
            title = stringResource(R.string.settings_theme),
            summary = stringResource(R.string.settings_theme_summary),
            onClick = actions.onOpenTheme,
        )
        SettingsSection.overview.forEach { section ->
            if (showKernelSettings || (section == SettingsSection.System && isLkmMode)) {
                ArrowPreference(
                    title = stringResource(section.title),
                    summary = stringResource(section.summary),
                    onClick = { actions.onOpenSection(section) },
                )
            }
        }
    }
}

@Composable
private fun SettingsSupportMiuix(actions: SettingsScreenActions) {
    val loadingDialog = rememberLoadingDialog()
    val showSendLogDialog = rememberSaveable { mutableStateOf(false) }
    Card(modifier = Modifier.padding(vertical = 12.dp).fillMaxWidth()) {
        ArrowPreference(
            title = stringResource(R.string.send_log),
            onClick = { showSendLogDialog.value = true },
        )
        ArrowPreference(
            title = stringResource(R.string.about),
            onClick = actions.onOpenAbout,
        )
        SendLogDialog(
            show = showSendLogDialog.value,
            onDismissRequest = { showSendLogDialog.value = false },
            loadingDialog = loadingDialog,
        )
    }
}

@Composable
private fun PermissionSettingsMiuix(uiState: SettingsUiState, actions: SettingsScreenActions) {
    Card(modifier = Modifier.padding(top = 12.dp).fillMaxWidth()) {
        val profileTemplate = stringResource(id = R.string.settings_profile_template)
        ArrowPreference(
            title = profileTemplate,
            summary = stringResource(id = R.string.settings_profile_template_summary),
            onClick = actions.onOpenProfileTemplate
        )
    }

    Card(modifier = Modifier.padding(top = 12.dp).fillMaxWidth()) {
        val suCompatModeItems = listOf(
            stringResource(id = R.string.settings_mode_enable_by_default),
            stringResource(id = R.string.settings_mode_disable_until_reboot),
            stringResource(id = R.string.settings_mode_disable_always),
        )

        val suSummary = when (uiState.suCompatStatus) {
            "unsupported" -> stringResource(id = R.string.feature_status_unsupported_summary)
            "managed" -> stringResource(id = R.string.feature_status_managed_summary)
            "forced" -> stringResource(id = R.string.feature_status_forced_summary)
            else -> stringResource(id = R.string.settings_sucompat_summary)
        }
        GlassDropdownPreference(
            backdrop = LocalPageBackdrop.current,
            title = stringResource(id = R.string.settings_sucompat),
            summary = suSummary,
            items = suCompatModeItems,
            enabled = uiState.suCompatStatus == "supported",
            selectedIndex = uiState.suCompatMode,
            onSelectedIndexChange = actions.onSetSuCompatMode
        )

        val selinuxHideSummary = when (uiState.selinuxHideStatus) {
            "unsupported" -> stringResource(id = R.string.feature_status_unsupported_summary)
            "managed" -> stringResource(id = R.string.feature_status_managed_summary)
            "forced" -> stringResource(id = R.string.feature_status_forced_summary)
            else -> stringResource(id = R.string.settings_selinux_hide_summary)
        }
        SwitchPreference(
            title = stringResource(id = R.string.settings_selinux_hide),
            summary = selinuxHideSummary,
            enabled = uiState.selinuxHideStatus == "supported",
            checked = uiState.isSelinuxHideEnabled,
            onCheckedChange = actions.onSetSelinuxHideEnabled
        )

        val sulogSummary = when (uiState.sulogStatus) {
            "unsupported" -> stringResource(id = R.string.feature_status_unsupported_summary)
            "managed" -> stringResource(id = R.string.feature_status_managed_summary)
            "forced" -> stringResource(id = R.string.feature_status_forced_summary)
            else -> stringResource(id = R.string.settings_sulog_summary)
        }
        SwitchPreference(
            title = stringResource(id = R.string.settings_sulog),
            summary = sulogSummary,
            enabled = uiState.sulogStatus == "supported",
            checked = uiState.isSulogEnabled,
            onCheckedChange = actions.onSetSulogEnabled
        )

        val adbRootSummary = when (uiState.adbRootStatus) {
            "unsupported" -> stringResource(id = R.string.feature_status_unsupported_summary)
            "managed" -> stringResource(id = R.string.feature_status_managed_summary)
            "forced" -> stringResource(id = R.string.feature_status_forced_summary)
            else -> stringResource(id = R.string.settings_adb_root_summary)
        }
        SwitchPreference(
            title = stringResource(id = R.string.settings_adb_root),
            summary = adbRootSummary,
            enabled = uiState.adbRootStatus == "supported",
            checked = uiState.isAdbRootEnabled,
            onCheckedChange = actions.onSetAdbRootEnabled
        )

        val shellSuAdbOnlySummary = when (uiState.shellSuAdbOnlyStatus) {
            "unsupported" -> stringResource(id = R.string.feature_status_unsupported_summary)
            "managed" -> stringResource(id = R.string.feature_status_managed_summary)
            "forced" -> stringResource(id = R.string.feature_status_forced_summary)
            else -> stringResource(id = R.string.settings_shell_su_adb_only_summary)
        }
        SwitchPreference(
            title = stringResource(id = R.string.settings_shell_su_adb_only),
            summary = shellSuAdbOnlySummary,
            enabled = uiState.shellSuAdbOnlyStatus == "supported",
            checked = uiState.isShellSuAdbOnlyEnabled,
            onCheckedChange = actions.onSetShellSuAdbOnlyEnabled
        )

        val avcSpoofSummary = when (uiState.avcSpoofStatus) {
            "unsupported" -> stringResource(id = R.string.feature_status_unsupported_summary)
            "managed" -> stringResource(id = R.string.feature_status_managed_summary)
            else -> stringResource(id = R.string.settings_avc_spoof_summary)
        }
        SwitchPreference(
            title = stringResource(id = R.string.settings_avc_spoof),
            summary = avcSpoofSummary,
            enabled = uiState.avcSpoofStatus == "supported",
            checked = uiState.isAvcSpoofEnabled,
            onCheckedChange = actions.onSetAvcSpoofEnabled
        )
    }
}

@Composable
private fun ModuleSettingsMiuix(uiState: SettingsUiState, actions: SettingsScreenActions) {
    Card(modifier = Modifier.padding(top = 12.dp).fillMaxWidth()) {
        ArrowPreference(
            title = stringResource(R.string.mount_backend),
            summary = stringResource(R.string.mount_link_summary),
            onClick = { actions.onOpenSection(SettingsSection.Mount) },
        )
    }
    Card(modifier = Modifier.padding(top = 12.dp).fillMaxWidth()) {
        SwitchPreference(
            title = stringResource(id = R.string.settings_module_check_update),
            summary = stringResource(id = R.string.settings_check_update_summary),
            checked = uiState.checkModuleUpdate,
            onCheckedChange = actions.onSetCheckModuleUpdate
        )

        val umountSummary = when (uiState.kernelUmountStatus) {
            "unsupported" -> stringResource(id = R.string.feature_status_unsupported_summary)
            "managed" -> stringResource(id = R.string.feature_status_managed_summary)
            "forced" -> stringResource(id = R.string.feature_status_forced_summary)
            else -> stringResource(id = R.string.settings_kernel_umount_summary)
        }
        SwitchPreference(
            title = stringResource(id = R.string.settings_kernel_umount),
            summary = umountSummary,
            enabled = uiState.kernelUmountStatus == "supported",
            checked = uiState.isKernelUmountEnabled,
            onCheckedChange = actions.onSetKernelUmountEnabled
        )

        SwitchPreference(
            title = stringResource(id = R.string.settings_umount_modules_default),
            summary = stringResource(id = R.string.settings_umount_modules_default_summary),
            checked = uiState.isDefaultUmountModules,
            onCheckedChange = actions.onSetDefaultUmountModules
        )

        SwitchPreference(
            title = stringResource(id = R.string.enable_web_debugging),
            summary = stringResource(id = R.string.enable_web_debugging_summary),
            checked = uiState.enableWebDebugging,
            onCheckedChange = actions.onSetEnableWebDebugging
        )

        if (uiState.isToolkitInstalled) {
            ArrowPreference(
                title = stringResource(R.string.settings_kernelsu_toolkit),
                summary = stringResource(R.string.settings_kernelsu_toolkit_summary),
                onClick = { actions.onOpenWebUi("ksu_toolkit", "KernelSU Toolkit") },
            )
        }
    }
}

@Composable
private fun SystemSettingsMiuix(
    uiState: SettingsUiState,
    actions: SettingsScreenActions,
    showKernelSettings: Boolean,
) {
    if (showKernelSettings) {
        Card(modifier = Modifier.padding(top = 12.dp).fillMaxWidth()) {
            SwitchPreference(
                title = stringResource(id = R.string.settings_soft_reboot),
                summary = stringResource(id = R.string.settings_soft_reboot_summary),
                enabled = !uiState.isLateLoadMode,
                checked = uiState.isLateLoadMode || uiState.useSoftReboot,
                onCheckedChange = actions.onSetUseSoftReboot
            )

            SwitchPreference(
                title = stringResource(id = R.string.settings_auto_jailbreak),
                summary = stringResource(id = R.string.settings_auto_jailbreak_summary),
                enabled = uiState.isLateLoadMode,
                checked = uiState.autoJailbreak,
                onCheckedChange = actions.onSetAutoJailbreak
            )
        }
    }

    if (uiState.isLkmMode) {
        val showUninstallDialog = rememberSaveable { mutableStateOf(false) }
        Card(modifier = Modifier.padding(top = 12.dp).fillMaxWidth()) {
            ArrowPreference(
                title = stringResource(R.string.settings_uninstall),
                enabled = !uiState.isLateLoadMode,
                onClick = { showUninstallDialog.value = true },
            )
        }
        UninstallDialog(
            show = showUninstallDialog.value,
            onDismissRequest = { showUninstallDialog.value = false },
        )
    }
}
