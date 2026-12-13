package me.weishu.kernelsu.ui.screen.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Rule
import androidx.compose.material.icons.filled.Adb
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DeveloperMode
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LayersClear
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SystemUpdateAlt
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.material.ExpressiveScaffold
import me.weishu.kernelsu.ui.component.material.SegmentedColumn
import me.weishu.kernelsu.ui.component.material.SegmentedDropdownItem
import me.weishu.kernelsu.ui.component.material.SegmentedListItem
import me.weishu.kernelsu.ui.component.material.SegmentedSwitchItem
import me.weishu.kernelsu.ui.component.material.SendLogBottomSheet
import me.weishu.kernelsu.ui.component.material.SnackBarHost
import me.weishu.kernelsu.ui.component.material.TopBarBackButton
import me.weishu.kernelsu.ui.component.material.expressiveTopAppBarColors
import me.weishu.kernelsu.ui.component.uninstalldialog.UninstallDialog

private val settingsGroupModifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 13.dp)

/**
 * @author weishu
 * @date 2023/1/1.
 */
@Composable
internal fun SettingPagerMaterial(
    uiState: SettingsUiState,
    actions: SettingsScreenActions,
    bottomInnerPadding: Dp,
    section: SettingsSection? = null,
    showKernelSettings: Boolean,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())
    val snackBarHost = remember { SnackbarHostState() }

    ExpressiveScaffold(
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(stringResource(section?.title ?: R.string.settings)) },
                navigationIcon = {
                    if (section != null) {
                        TopBarBackButton(
                            onClick = actions.onBack,
                            contentDescription = stringResource(R.string.settings),
                        )
                    }
                },
                colors = expressiveTopAppBarColors(),
                windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                scrollBehavior = scrollBehavior,
            )
        },
        snackbarHost = { SnackBarHost(hostState = snackBarHost, modifier = Modifier.padding(bottom = bottomInnerPadding)) },
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .verticalScroll(rememberScrollState()),
        ) {
            when (section) {
                null -> {
                    SettingsOverviewMaterial(actions, showKernelSettings, uiState.isLkmMode)
                    SettingsFeedbackMaterial(actions, snackBarHost)
                }

                SettingsSection.Permissions -> if (showKernelSettings) SettingsPermissionsMaterial(uiState, actions)
                SettingsSection.Modules -> if (showKernelSettings) SettingsModulesMaterial(uiState, actions)
                SettingsSection.Mount -> MountSettings()
                SettingsSection.System -> SettingsSystemMaterial(uiState, actions, showKernelSettings)
            }
            Spacer(Modifier.height(8.dp + bottomInnerPadding))
        }
    }
}

@Composable
private fun SettingsOverviewMaterial(
    actions: SettingsScreenActions,
    showKernelSettings: Boolean,
    isLkmMode: Boolean,
) {
    SegmentedColumn(modifier = settingsGroupModifier) {
        item {
            SettingsLinkMaterial(
                R.string.settings_theme,
                R.string.settings_theme_summary,
                Icons.Filled.Palette,
                actions.onOpenTheme,
            )
        }
        SettingsSection.overview.forEach { section ->
            if (showKernelSettings || (section == SettingsSection.System && isLkmMode)) {
                item(key = section) {
                    val icon = when (section) {
                        SettingsSection.Permissions -> Icons.Filled.AdminPanelSettings
                        SettingsSection.Mount -> Icons.Outlined.Layers
                        SettingsSection.Modules -> Icons.Filled.Extension
                        SettingsSection.System -> Icons.Filled.Build
                    }
                    SettingsLinkMaterial(section.title, section.summary, icon) { actions.onOpenSection(section) }
                }
            }
        }
    }
}

@Composable
private fun SettingsFeedbackMaterial(
    actions: SettingsScreenActions,
    snackBarHost: SnackbarHostState,
) {
    var showBottomSheet by remember { mutableStateOf(false) }
    SegmentedColumn(modifier = settingsGroupModifier) {
        item {
            SegmentedListItem(
                onClick = { showBottomSheet = true },
                headlineContent = { Text(stringResource(R.string.send_log)) },
                leadingContent = { Icon(Icons.Filled.BugReport, stringResource(R.string.send_log)) },
            )
        }
        item {
            SegmentedListItem(
                onClick = actions.onOpenAbout,
                headlineContent = { Text(stringResource(R.string.about)) },
                leadingContent = { Icon(Icons.Filled.Info, stringResource(R.string.about)) },
            )
        }
    }
    if (showBottomSheet) {
        SendLogBottomSheet(
            onDismiss = { showBottomSheet = false },
            snackbarHostState = snackBarHost,
        )
    }
}

@Composable
private fun SettingsPermissionsMaterial(uiState: SettingsUiState, actions: SettingsScreenActions) {
    SegmentedColumn(modifier = settingsGroupModifier) {
        item {
            SettingsLinkMaterial(
                R.string.settings_profile_template,
                R.string.settings_profile_template_summary,
                Icons.Filled.Description,
                actions.onOpenProfileTemplate,
            )
        }
    }
    SegmentedColumn(modifier = settingsGroupModifier) {
        item {
            SegmentedDropdownItem(
                icon = Icons.Filled.AdminPanelSettings,
                title = stringResource(R.string.settings_sucompat),
                summary = settingsFeatureSummary(uiState.suCompatStatus, R.string.settings_sucompat_summary),
                items = listOf(
                    stringResource(R.string.settings_mode_enable_by_default),
                    stringResource(R.string.settings_mode_disable_until_reboot),
                    stringResource(R.string.settings_mode_disable_always),
                ),
                enabled = uiState.suCompatStatus == "supported",
                selectedIndex = uiState.suCompatMode,
                onItemSelected = actions.onSetSuCompatMode,
            )
        }
        item {
            SegmentedSwitchItem(
                icon = Icons.Filled.Security,
                title = stringResource(R.string.settings_selinux_hide),
                summary = settingsFeatureSummary(uiState.selinuxHideStatus, R.string.settings_selinux_hide_summary),
                enabled = uiState.selinuxHideStatus == "supported",
                checked = uiState.isSelinuxHideEnabled,
                onCheckedChange = actions.onSetSelinuxHideEnabled,
            )
        }
        item {
            SegmentedSwitchItem(
                icon = Icons.AutoMirrored.Filled.Article,
                title = stringResource(R.string.settings_sulog),
                summary = settingsFeatureSummary(uiState.sulogStatus, R.string.settings_sulog_summary),
                enabled = uiState.sulogStatus == "supported",
                checked = uiState.isSulogEnabled,
                onCheckedChange = actions.onSetSulogEnabled,
            )
        }
        item {
            SegmentedSwitchItem(
                icon = Icons.Filled.Adb,
                title = stringResource(R.string.settings_adb_root),
                summary = settingsFeatureSummary(uiState.adbRootStatus, R.string.settings_adb_root_summary),
                enabled = uiState.adbRootStatus == "supported",
                checked = uiState.isAdbRootEnabled,
                onCheckedChange = actions.onSetAdbRootEnabled,
            )
        }
        item {
            SegmentedSwitchItem(
                icon = Icons.Filled.VerifiedUser,
                title = stringResource(R.string.settings_shell_su_adb_only),
                summary = settingsFeatureSummary(uiState.shellSuAdbOnlyStatus, R.string.settings_shell_su_adb_only_summary),
                enabled = uiState.shellSuAdbOnlyStatus == "supported",
                checked = uiState.isShellSuAdbOnlyEnabled,
                onCheckedChange = actions.onSetShellSuAdbOnlyEnabled,
            )
        }
        item {
            SegmentedSwitchItem(
                icon = Icons.Filled.EditNote,
                title = stringResource(R.string.settings_avc_spoof),
                summary = settingsFeatureSummary(uiState.avcSpoofStatus, R.string.settings_avc_spoof_summary, showForced = false),
                enabled = uiState.avcSpoofStatus == "supported",
                checked = uiState.isAvcSpoofEnabled,
                onCheckedChange = actions.onSetAvcSpoofEnabled,
            )
        }
    }
}

@Composable
private fun SettingsModulesMaterial(uiState: SettingsUiState, actions: SettingsScreenActions) {
    SegmentedColumn(modifier = settingsGroupModifier) {
        item {
            SettingsLinkMaterial(R.string.mount_backend, R.string.mount_link_summary, Icons.Outlined.Layers) {
                actions.onOpenSection(SettingsSection.Mount)
            }
        }
    }
    SegmentedColumn(modifier = settingsGroupModifier) {
        item {
            SegmentedSwitchItem(
                icon = Icons.Filled.SystemUpdateAlt,
                title = stringResource(R.string.settings_module_check_update),
                summary = stringResource(R.string.settings_check_update_summary),
                checked = uiState.checkModuleUpdate,
                onCheckedChange = actions.onSetCheckModuleUpdate,
            )
        }
        item {
            SegmentedSwitchItem(
                icon = Icons.Filled.LayersClear,
                title = stringResource(R.string.settings_kernel_umount),
                summary = settingsFeatureSummary(uiState.kernelUmountStatus, R.string.settings_kernel_umount_summary),
                enabled = uiState.kernelUmountStatus == "supported",
                checked = uiState.isKernelUmountEnabled,
                onCheckedChange = actions.onSetKernelUmountEnabled,
            )
        }
        item {
            SegmentedSwitchItem(
                icon = Icons.AutoMirrored.Filled.Rule,
                title = stringResource(R.string.settings_umount_modules_default),
                summary = stringResource(R.string.settings_umount_modules_default_summary),
                checked = uiState.isDefaultUmountModules,
                onCheckedChange = actions.onSetDefaultUmountModules,
            )
        }
        item {
            SegmentedSwitchItem(
                icon = Icons.Filled.DeveloperMode,
                title = stringResource(R.string.enable_web_debugging),
                summary = stringResource(R.string.enable_web_debugging_summary),
                checked = uiState.enableWebDebugging,
                onCheckedChange = actions.onSetEnableWebDebugging,
            )
        }
    }
    if (uiState.isToolkitInstalled) {
        SegmentedColumn(modifier = settingsGroupModifier) {
            item {
                SettingsLinkMaterial(
                    R.string.settings_kernelsu_toolkit,
                    R.string.settings_kernelsu_toolkit_summary,
                    Icons.Filled.Build,
                ) {
                    actions.onOpenWebUi("ksu_toolkit", "KernelSU Toolkit")
                }
            }
        }
    }
}

@Composable
private fun SettingsSystemMaterial(
    uiState: SettingsUiState,
    actions: SettingsScreenActions,
    showKernelSettings: Boolean,
) {
    if (showKernelSettings) {
        SegmentedColumn(modifier = settingsGroupModifier) {
            item {
                SegmentedSwitchItem(
                    icon = Icons.Filled.RestartAlt,
                    title = stringResource(R.string.settings_soft_reboot),
                    summary = stringResource(R.string.settings_soft_reboot_summary),
                    enabled = !uiState.isLateLoadMode,
                    checked = uiState.isLateLoadMode || uiState.useSoftReboot,
                    onCheckedChange = actions.onSetUseSoftReboot,
                )
            }
            item {
                SegmentedSwitchItem(
                    icon = Icons.Filled.FlashOn,
                    title = stringResource(R.string.settings_auto_jailbreak),
                    summary = stringResource(R.string.settings_auto_jailbreak_summary),
                    enabled = uiState.isLateLoadMode,
                    checked = uiState.autoJailbreak,
                    onCheckedChange = actions.onSetAutoJailbreak,
                )
            }
        }
    }
    if (uiState.isLkmMode) {
        var showUninstallDialog by rememberSaveable { mutableStateOf(false) }
        SegmentedColumn(modifier = settingsGroupModifier) {
            item {
                val uninstall = stringResource(R.string.settings_uninstall)
                SegmentedListItem(
                    onClick = { showUninstallDialog = true },
                    enabled = !uiState.isLateLoadMode,
                    headlineContent = { Text(uninstall) },
                    leadingContent = { Icon(Icons.Filled.Delete, uninstall) },
                )
            }
        }
        UninstallDialog(
            show = showUninstallDialog,
            onDismissRequest = { showUninstallDialog = false },
        )
    }
}

@Composable
private fun SettingsLinkMaterial(
    @StringRes title: Int,
    @StringRes summary: Int,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    SegmentedListItem(
        onClick = onClick,
        headlineContent = { Text(stringResource(title)) },
        supportingContent = { Text(stringResource(summary)) },
        leadingContent = { Icon(icon, contentDescription = null) },
        trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null) },
    )
}
