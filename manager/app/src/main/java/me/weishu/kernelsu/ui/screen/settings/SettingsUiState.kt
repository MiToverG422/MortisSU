package me.weishu.kernelsu.ui.screen.settings

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.res.stringResource
import com.materialkolor.dynamiccolor.ColorSpec
import kotlinx.serialization.Serializable
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.theme.PaletteStyle

@Immutable
data class SettingsUiState(
    val checkUpdate: Boolean = true,
    val checkModuleUpdate: Boolean = true,
    val themeMode: Int = 0,
    val miuixMonet: Boolean = false,
    val keyColor: Int = 0,
    val colorStyle: String = PaletteStyle.TonalSpot.name,
    val colorSpec: String = ColorSpec.SpecVersion.Default.name,
    val enableOfficialLauncher: Boolean = false,
    val classicUi: Boolean = false,
    val showSwitchIcon: Boolean = false,
    val scrollAnimation: Boolean = false,
    val enablePredictiveBack: Boolean = true,
    val enableSwipeDismiss: Boolean = true,
    val pagerInterceptionMode: Int = 1,
    val enableBlur: Boolean = true,
    val enableFloatingBottomBar: Boolean = false,
    val enableFloatingBottomBarBlur: Boolean = false,
    val enableMaterialFloatingBottomBar: Boolean = false,
    val enableNavigationBadge: Boolean = true,
    val pageScale: Float = 1.0f,
    val cardCornerRadius: Int? = null,
    val moduleDescriptionMaxLines: Int = 4,
    val enableWebDebugging: Boolean = false,

    // WebUI Modules shortcut entry
    val isToolkitInstalled: Boolean = false,

    // Su Compat
    val suCompatStatus: String = "",
    val suCompatMode: Int = 0, // 0: enable default, 1: disable until reboot, 2: disable always
    val isSuEnabled: Boolean = false,

    // Kernel Umount
    val kernelUmountStatus: String = "",
    val isKernelUmountEnabled: Boolean = false,

    // SELinux Hide
    val selinuxHideStatus: String = "",
    val isSelinuxHideEnabled: Boolean = false,

    // SU Log
    val sulogStatus: String = "",
    val isSulogEnabled: Boolean = false,

    // Avc spoof
    val avcSpoofStatus: String = "",
    val isAvcSpoofEnabled: Boolean = true,

    // Umount Modules
    val isDefaultUmountModules: Boolean = false,

    // ADB Root
    val adbRootStatus: String = "",
    val isAdbRootEnabled: Boolean = false,

    // Shell SU ADB Only
    val shellSuAdbOnlyStatus: String = "",
    val isShellSuAdbOnlyEnabled: Boolean = false,

    val isLkmMode: Boolean = false,
    val isLateLoadMode: Boolean = false,

    // Auto Jailbreak
    val autoJailbreak: Boolean = false,

    // Soft Reboot
    val useSoftReboot: Boolean = false
)

@Serializable
enum class SettingsSection(
    @get:StringRes val title: Int,
    @get:StringRes val summary: Int,
) {
    Permissions(R.string.settings_section_permissions, R.string.settings_section_permissions_summary),
    Modules(R.string.settings_section_modules, R.string.settings_section_modules_summary),
    System(R.string.settings_section_system, R.string.settings_section_system_summary),
    Mount(R.string.mount_backend, R.string.mount_link_summary);

    companion object {
        val overview = entries.filterNot { it == Mount }
    }
}

@Immutable
data class SettingsScreenActions(
    val onBack: () -> Unit,
    val onSetCheckModuleUpdate: (Boolean) -> Unit,
    val onOpenTheme: () -> Unit,
    val onOpenSection: (SettingsSection) -> Unit,
    val onOpenProfileTemplate: () -> Unit,
    val onSetSuCompatMode: (Int) -> Unit,
    val onSetKernelUmountEnabled: (Boolean) -> Unit,
    val onSetSelinuxHideEnabled: (Boolean) -> Unit,
    val onSetSulogEnabled: (Boolean) -> Unit,
    val onSetAdbRootEnabled: (Boolean) -> Unit,
    val onSetShellSuAdbOnlyEnabled: (Boolean) -> Unit,
    val onSetAvcSpoofEnabled: (Boolean) -> Unit,
    val onSetDefaultUmountModules: (Boolean) -> Unit,
    val onSetEnableWebDebugging: (Boolean) -> Unit,
    val onSetAutoJailbreak: (Boolean) -> Unit,
    val onSetUseSoftReboot: (Boolean) -> Unit,
    val onOpenWebUi: (String, String) -> Unit,
    val onOpenAbout: () -> Unit,
)

@Composable
internal fun settingsFeatureSummary(status: String, @StringRes fallback: Int, showForced: Boolean = true): String =
    stringResource(
        when (status) {
            "unsupported" -> R.string.feature_status_unsupported_summary
            "managed" -> R.string.feature_status_managed_summary
            "forced" -> if (showForced) R.string.feature_status_forced_summary else fallback
            else -> fallback
        }
    )
