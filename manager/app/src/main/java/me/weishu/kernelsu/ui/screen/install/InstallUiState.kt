package me.weishu.kernelsu.ui.screen.install

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.res.stringResource
import me.weishu.kernelsu.ui.component.dialog.rememberConfirmDialog
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.util.KpmBackend
import me.weishu.kernelsu.ui.util.KpmImageAction
import me.weishu.kernelsu.ui.util.KpmImageInfo
import me.weishu.kernelsu.ui.util.KpmStatus
import me.weishu.kernelsu.ui.util.LkmSelection

@Immutable
internal data class InstallUiState(
    val installMethod: InstallMethod?,
    val lkmSelection: LkmSelection,
    val partitionSelectionIndex: Int,
    val displayPartitions: List<String>,
    val remotePartitionSelectionIndex: Int,
    val remoteDisplayPartitions: List<String>,
    val currentKmi: String,
    val slotSuffix: String,
    val installMethodOptions: List<InstallMethod>,
    val canSelectPartition: Boolean,
    val showInstallOptions: Boolean,
    val advancedOptionsShown: Boolean,
    val allowShell: Boolean,
    val enableAdb: Boolean,
    val forceBackup: Boolean,
    val canForceBackup: Boolean,
    val showKpmOptions: Boolean,
    val kpm: KpmInstallUiState,
) {
    val canContinue: Boolean
        get() = if (kpm.action == KpmImageAction.FollowKernel) installMethod != null else kpm.canStart
}

@Immutable
internal data class KpmInstallUiState(
    val action: KpmImageAction,
    val backend: KpmBackend?,
    val autoExtract: Boolean,
    val showAutoExtract: Boolean,
    val imageName: String?,
    val imageInfo: KpmImageInfo?,
    val checkingImage: Boolean,
    val combinesInitBoot: Boolean,
    val sameBoot: Boolean,
    val directInstall: Boolean,
    val standalone: Boolean,
    val bootTargetReady: Boolean,
    val requireBootTarget: Boolean,
    val ota: Boolean,
    val fromPackage: Boolean,
) {
    val showSourceOptions: Boolean
        get() = action != KpmImageAction.FollowKernel && bootTargetReady && !sameBoot && !ota

    val useAutomaticSource: Boolean
        get() = !sameBoot && (fromPackage || ((ota || (showAutoExtract && autoExtract)) && backend?.canAutoExtract == true))

    val installsBootOnly: Boolean
        get() = standalone && useAutomaticSource

    val startLabel: Int
        get() = when (action) {
            KpmImageAction.FollowKernel -> R.string.install_next
            KpmImageAction.Patch -> if (installsBootOnly) R.string.kpm_start_install_patch else R.string.kpm_start_patch
            KpmImageAction.Unpatch -> if (installsBootOnly) R.string.kpm_start_install_unpatch else R.string.kpm_start_unpatch
        }

    val canStart: Boolean
        get() = action != KpmImageAction.FollowKernel && bootTargetReady && backend?.canPatch == true &&
            when {
                sameBoot -> !directInstall || backend.canAutoExtract
                useAutomaticSource -> true
                ota -> false
                else -> imageInfo?.patched == (action == KpmImageAction.Unpatch)
            }
}

internal val KpmImageAction.label: Int
    get() = when (this) {
        KpmImageAction.FollowKernel -> R.string.kpm_follow_kernel
        KpmImageAction.Patch -> R.string.kpm_apply_patch
        KpmImageAction.Unpatch -> R.string.kpm_undo_patch
    }

@Composable
internal fun kpmAutoExtractSummary(state: KpmInstallUiState): String {
    val backend = state.backend
    return stringResource(
        when {
            backend == null -> R.string.kpm_checking_status
            backend.status == KpmStatus.Unsupported -> R.string.kpm_install_unsupported
            !backend.canPatch -> R.string.kpm_patch_tools_missing
            backend.status == KpmStatus.RootRequired -> R.string.kpm_auto_extract_root
            backend.canAutoExtract && state.ota -> R.string.kpm_auto_extract_inactive
            backend.canAutoExtract && state.standalone -> R.string.kpm_auto_install_summary
            backend.canAutoExtract -> R.string.kpm_auto_extract_summary
            else -> R.string.kpm_auto_extract_unavailable
        },
    )
}

@Composable
internal fun kpmSelectedImageSummary(state: KpmInstallUiState): String? {
    val image = state.imageName ?: return null
    val details = state.imageInfo
    val status = when {
        state.checkingImage -> stringResource(R.string.kpm_checking_image)
        details == null -> stringResource(R.string.kpm_image_unreadable)
        !details.patched && state.action == KpmImageAction.Unpatch -> stringResource(R.string.kpm_image_not_patched)
        details.embeddedModules.isNotEmpty() -> stringResource(
            R.string.kpm_image_embedded_modules,
            details.embeddedModules.joinToString(", "),
        )
        details.patched && state.action == KpmImageAction.Patch -> stringResource(R.string.kpm_image_already_patched)
        else -> return image
    }
    return "$image\n$status"
}

@Immutable
internal data class InstallScreenActions(
    val onBack: () -> Unit,
    val onSelectMethod: (InstallMethod) -> Unit,
    val onDownloadFile: () -> Unit,
    val onSelectBootImage: () -> Unit,
    val onSelectKpmImage: () -> Unit,
    val onSelectKpmAction: (KpmImageAction) -> Unit,
    val onToggleKpmAutoExtract: (Boolean) -> Unit,
    val onSelectAnyKernel: () -> Unit,
    val onUploadLkm: () -> Unit,
    val onClearLkm: () -> Unit,
    val onSelectPartition: (Int) -> Unit,
    val onNext: () -> Unit,
    val onAdvancedOptionsClicked: () -> Unit,
    val onSelectAllowShell: (Boolean) -> Unit,
    val onSelectEnableAdb: (Boolean) -> Unit,
    val onSelectForceBackup: (Boolean) -> Unit,
)

@Composable
internal fun kpmModeSummary(kpm: KpmInstallUiState): String {
    val description = stringResource(R.string.kpm_patch_summary)
    if (kpm.action == KpmImageAction.FollowKernel) return description
    val guidance = when {
        kpm.requireBootTarget -> stringResource(R.string.kpm_boot_target_required)
        kpm.sameBoot && kpm.backend?.canPatch == false -> kpmAutoExtractSummary(kpm)
        kpm.ota && kpm.backend?.canAutoExtract == false -> stringResource(R.string.kpm_ota_unavailable)
        kpm.sameBoot && kpm.directInstall && kpm.backend?.canAutoExtract == false -> kpmAutoExtractSummary(kpm)
        kpm.sameBoot && kpm.ota -> stringResource(R.string.kpm_same_boot_ota)
        kpm.sameBoot && kpm.directInstall -> stringResource(R.string.kpm_same_boot_install)
        kpm.sameBoot -> stringResource(R.string.kpm_same_boot_export)
        kpm.ota && kpm.combinesInitBoot -> stringResource(R.string.kpm_ota_install)
        kpm.directInstall && kpm.combinesInitBoot -> stringResource(R.string.kpm_combined_install)
        kpm.combinesInitBoot -> stringResource(R.string.kpm_combined_export)
        kpm.standalone && !kpm.installsBootOnly -> stringResource(R.string.kpm_file_export_summary)
        else -> null
    }
    val packageSource = if (kpm.fromPackage) {
        stringResource(R.string.kpm_boot_from_package)
    } else {
        null
    }
    return listOfNotNull(description, guidance, packageSource).joinToString("\n")
}

@Composable
internal fun installMethodSelection(actions: InstallScreenActions): (InstallMethod) -> Unit {
    val dialog = rememberConfirmDialog(onConfirm = { actions.onSelectMethod(InstallMethod.DirectInstallToInactiveSlot) })
    val title = stringResource(android.R.string.dialog_alert_title)
    val warning = stringResource(R.string.install_inactive_slot_warning)
    return { method ->
        when (method) {
            is InstallMethod.SelectFile -> actions.onSelectBootImage()
            is InstallMethod.DownloadFile -> actions.onDownloadFile()
            InstallMethod.DirectInstall -> actions.onSelectMethod(method)
            InstallMethod.DirectInstallToInactiveSlot -> dialog.showConfirm(title, warning)
            is InstallMethod.AnyKernel -> actions.onSelectAnyKernel()
        }
    }
}
