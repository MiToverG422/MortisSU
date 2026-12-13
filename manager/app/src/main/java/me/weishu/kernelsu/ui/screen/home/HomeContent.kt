package me.weishu.kernelsu.ui.screen.home

import me.weishu.kernelsu.ui.uiFlag
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.WarningLevel
import me.weishu.kernelsu.ui.component.dialog.rememberConfirmDialog

@Composable
internal fun HomeNotices(
    state: HomeUiState,
    actions: HomeActions,
    notice: @Composable (message: String, level: WarningLevel, onClick: (() -> Unit)?) -> Unit,
) {
    if (state.checkUpdateEnabled) {
        val newVersion = state.latestVersionInfo
        val title = stringResource(R.string.module_changelog)
        val updateText = stringResource(R.string.module_update)
        val updateDialog = rememberConfirmDialog(onConfirm = { actions.onOpenUrl(newVersion.downloadUrl) })
        AnimatedVisibility(
            visible = state.hasUpdate,
            enter = fadeIn() + expandVertically(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            notice(
                stringResource(R.string.new_version_available, newVersion.versionCode),
                WarningLevel.Notice,
            ) {
                if (newVersion.changelog.isEmpty()) {
                    actions.onOpenUrl(newVersion.downloadUrl)
                } else {
                    updateDialog.showConfirm(
                        title = title,
                        content = newVersion.changelog,
                        markdown = true,
                        confirm = updateText,
                    )
                }
            }
        }
    }
    if (state.showManagerPrBuildWarning) {
        notice(stringResource(R.string.home_pr_build_warning), WarningLevel.Notice, null)
    } else if (state.showKernelPrBuildWarning) {
        notice(stringResource(R.string.home_pr_kernel_warning), WarningLevel.Notice, null)
    }
    if (state.showGkiWarning) {
        notice(stringResource(R.string.home_gki_warning), WarningLevel.Notice, null)
    }
    if (state.requiresNewKernel) {
        val message = if (state.canInstallKernelUpdate) R.string.require_kernel_version else R.string.require_kernel_version_gki
        notice(
            stringResource(message), WarningLevel.Error,
            actions.onInstallClick.takeIf { state.canInstallKernelUpdate },
        )
    }
    if (state.requiresNewManager) {
        notice(stringResource(R.string.require_manager_version), WarningLevel.Error, null)
    }
    if (state.showLkmUpdate) {
        notice(stringResource(R.string.home_lkm_update_available), WarningLevel.Notice, actions.onInstallClick)
    }
    if (state.showRootWarning) {
        notice(stringResource(R.string.grant_root_failed), WarningLevel.Error, null)
    }
}

internal data class HomeInfoItem(
    val label: String,
    val value: String,
    val onClick: (() -> Unit)? = null,
)

internal data class HomeInformation(val system: List<HomeInfoItem>, val security: List<HomeInfoItem>)

@Composable
internal fun homeInformation(
    systemInfo: SystemInfo,
    corePatchVersion: String?,
    zygiskVersion: String,
    metamoduleVersion: String,
    onCorePatchInstallClick: (() -> Unit)?,
    classicOrder: Boolean = false,
): HomeInformation {
    val selinuxDisplay = when (systemInfo.selinuxStatus) {
        "Enforcing" -> stringResource(R.string.selinux_status_enforcing)
        "Permissive" -> stringResource(R.string.selinux_status_permissive)
        "Disabled" -> stringResource(R.string.selinux_status_disabled)
        else -> stringResource(R.string.selinux_status_unknown)
    }
    val seccompDisplay = when (systemInfo.seccompStatus) {
        -1 -> stringResource(R.string.seccomp_status_not_supported)
        0 -> stringResource(R.string.seccomp_status_disabled)
        1 -> stringResource(R.string.seccomp_status_strict)
        2 -> stringResource(R.string.seccomp_status_filter)
        else -> stringResource(R.string.seccomp_status_unknown)
    }
    val manager = HomeInfoItem(stringResource(R.string.home_manager_version), systemInfo.managerVersion)
    val kernel = HomeInfoItem(stringResource(R.string.home_kernel), systemInfo.kernelVersion)
    val corePatch = corePatchVersion?.let {
        HomeInfoItem(stringResource(R.string.kpm_version), it, onCorePatchInstallClick)
    }
    val metamodule = if (uiFlag("hide_metamodule")) null else HomeInfoItem(stringResource(R.string.home_mount_implementation), metamoduleVersion)
    val zygisk = if (uiFlag("hide_zygisk")) null else HomeInfoItem(stringResource(R.string.home_zygisk_implementation), zygiskVersion)
    val device = HomeInfoItem(stringResource(R.string.home_device_model), systemInfo.deviceModel)
    val fingerprint = if (uiFlag("hide_fingerprint")) null else HomeInfoItem(stringResource(R.string.home_fingerprint), systemInfo.fingerprint)
    val system = if (classicOrder) {
        listOfNotNull(kernel, corePatch, metamodule, zygisk, device, manager, fingerprint)
    } else {
        listOfNotNull(manager, kernel, corePatch, metamodule, zygisk, device, fingerprint)
    }
    return HomeInformation(
        system = system,
        security = listOfNotNull(
            if (uiFlag("hide_selinux")) null else HomeInfoItem(stringResource(R.string.home_selinux_status), selinuxDisplay),
            if (uiFlag("hide_seccomp")) null else HomeInfoItem(stringResource(R.string.home_seccomp_status), seccompDisplay),
        ),
    )
}
