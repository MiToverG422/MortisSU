package me.weishu.kernelsu.ui.viewmodel

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import android.os.SystemClock
import android.system.Os
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.weishu.kernelsu.BuildConfig
import me.weishu.kernelsu.Natives
import me.weishu.kernelsu.data.model.Module
import me.weishu.kernelsu.data.repository.ModuleRepository
import me.weishu.kernelsu.data.repository.ModuleRepositoryImpl
import me.weishu.kernelsu.data.repository.SettingsRepository
import me.weishu.kernelsu.data.repository.SettingsRepositoryImpl
import me.weishu.kernelsu.R
import me.weishu.kernelsu.getKernelVersion
import me.weishu.kernelsu.ksuApp
import me.weishu.kernelsu.ui.screen.home.HomeUiState
import me.weishu.kernelsu.ui.screen.home.SystemInfo
import me.weishu.kernelsu.ui.screen.home.getManagerVersion
import me.weishu.kernelsu.ui.util.KPM_UI_ENABLED
import me.weishu.kernelsu.ui.util.KpmBackend
import me.weishu.kernelsu.ui.util.checkNewVersion
import me.weishu.kernelsu.ui.util.getKpmBackend
import me.weishu.kernelsu.ui.util.getSELinuxStatusRaw
import me.weishu.kernelsu.ui.util.module.LatestVersionInfo
import me.weishu.kernelsu.ui.util.readMountPolicy
import me.weishu.kernelsu.ui.util.resolveDeviceName
import me.weishu.kernelsu.ui.util.rootAvailable

internal data class HomeComponentVersions(
    val corePatch: KpmBackend?,
    val zygisk: String?,
    val mountImplementation: String?,
)

class HomeViewModel(
    private val settingsRepo: SettingsRepository = SettingsRepositoryImpl(),
    private val moduleRepo: ModuleRepository = ModuleRepositoryImpl(),
) : ViewModel() {

    private companion object {
        const val UPDATE_CHECK_INTERVAL_MILLIS = 60 * 60 * 1_000L
        const val UPDATE_RETRY_INTERVAL_MILLIS = 5 * 60 * 1_000L
        // Zygisk Next and NeoZygisk share the same module ID.
        val zygiskImplementationIds = setOf("zygisksu", "rezygisk")
    }

    private val prefs = ksuApp.getSharedPreferences("settings", Context.MODE_PRIVATE)
    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        when (key) {
            "enable_official_launcher" -> _uiState.update { it.copy(appName = buildState().appName) }
            "classic_ui" -> _uiState.update { it.copy(classicUi = buildState().classicUi) }
        }
    }

    private val _uiState = MutableStateFlow(buildState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _componentVersions = MutableStateFlow<HomeComponentVersions?>(null)
    internal val componentVersions = _componentVersions.asStateFlow()
    private var componentVersionsJob: Job? = null
    private var updateCheckInProgress = false
    private var nextUpdateCheckAt = 0L

    init {
        prefs.registerOnSharedPreferenceChangeListener(listener)
    }

    override fun onCleared() {
        prefs.unregisterOnSharedPreferenceChangeListener(listener)
        super.onCleared()
    }

    fun refresh() {
        refreshComponentVersions()
        viewModelScope.launch {
            val baseState = withContext(Dispatchers.IO) { buildState() }
            _uiState.update { baseState.copy(latestVersionInfo = it.latestVersionInfo) }
            if (!baseState.checkUpdateEnabled || updateCheckInProgress ||
                SystemClock.elapsedRealtime() < nextUpdateCheckAt
            ) return@launch

            updateCheckInProgress = true
            try {
                val latestVersionInfo = checkNewVersion()
                val interval = if (latestVersionInfo.versionCode > 0) {
                    _uiState.update { it.copy(latestVersionInfo = latestVersionInfo) }
                    UPDATE_CHECK_INTERVAL_MILLIS
                } else {
                    UPDATE_RETRY_INTERVAL_MILLIS
                }
                nextUpdateCheckAt = SystemClock.elapsedRealtime() + interval
            } finally {
                updateCheckInProgress = false
            }
        }
    }

    internal fun refreshComponentVersions() {
        if (componentVersionsJob?.isActive == true) return
        componentVersionsJob = viewModelScope.launch {
            val mountReport = async(Dispatchers.IO) {
                if (!_uiState.value.isRootAvailable) return@async null
                runCatching { readMountPolicy().report }.getOrNull()
            }
            val modules = async {
                if (!_uiState.value.isRootAvailable) return@async emptyList()
                moduleRepo.getModules().getOrNull().orEmpty().filter { it.enabled && !it.remove }
            }
            val corePatch = if (KPM_UI_ENABLED) {
                try {
                    getKpmBackend(checkAutoExtract = false)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w("HomeViewModel", "Failed to read the kernel patch version", e)
                    null
                }
            } else null
            val enabledModules = modules.await()
            val report = mountReport.await()
            val implementation = when (report?.state) {
                "mounted" -> {
                    val engine = when {
                        report.overlay.isNotEmpty() && report.magic.isNotEmpty() -> ksuApp.getString(R.string.home_mount_hybrid)
                        report.overlay.isNotEmpty() -> "OverlayFS"
                        report.magic.isNotEmpty() -> "Magic Mount"
                        else -> null
                    }
                    engine?.let { ksuApp.getString(R.string.home_builtin_mount, it) }
                }
                "external" -> enabledModules.firstOrNull { it.id == report.detail }?.nameAndVersion() ?: report.detail
                "external_missing" -> ksuApp.getString(R.string.mount_meta_missing)
                "off" -> ksuApp.getString(R.string.mount_off)
                "empty" -> ksuApp.getString(R.string.mount_empty)
                "failed" -> ksuApp.getString(R.string.mount_failure, report.detail)
                else -> enabledModules.firstOrNull { it.metamodule }?.nameAndVersion()
            }
            _componentVersions.value = HomeComponentVersions(
                corePatch = corePatch,
                zygisk = enabledModules.filter { it.id in zygiskImplementationIds }
                    .sortedBy { it.id }
                    .joinToString("\n") { it.nameAndVersion() }
                    .ifEmpty { null },
                mountImplementation = implementation,
            )
        }
    }

    private fun Module.nameAndVersion(): String {
        val displayName = name.trim().ifEmpty { id }
        val displayVersion = version.trim()
        return if (displayVersion.isEmpty()) displayName else "$displayName $displayVersion"
    }

    private fun buildState(): HomeUiState {
        val prefs = ksuApp.getSharedPreferences("settings", Context.MODE_PRIVATE)
        val isOfficial = prefs.getBoolean("enable_official_launcher", false)
        val classicUi = prefs.getBoolean("classic_ui", false)
        val appName = if (isOfficial) ksuApp.getString(R.string.app_name_official) else ksuApp.getString(R.string.app_name)
        val kernelVersion = getKernelVersion()
        val isManager = Natives.isManager
        val ksuVersion = if (isManager) Natives.version else null
        val kernelUAPIVersion = if (isManager) Natives.kernelUAPIVersion else null
        val managerUAPIVersion = Natives.managerUAPIVersion
        val lkmMode = ksuVersion?.let { if (kernelVersion.isGKI()) Natives.isLkmMode else null }
        val isRootAvailable = rootAvailable()
        val managerVersion = getManagerVersion(ksuApp)

        return HomeUiState(
            appName = appName,
            classicUi = classicUi,
            kernelVersion = kernelVersion,
            ksuVersion = ksuVersion,
            lkmMode = lkmMode,
            isLkmBundled = lkmMode == true && Natives.isLkmBundled,
            isManager = isManager,
            isManagerPrBuild = BuildConfig.IS_PR_BUILD,
            isKernelPrBuild = Natives.isPrBuild,
            requiresNewKernel = isManager && Natives.managerUAPIVersion > Natives.kernelUAPIVersion,
            requiresNewManager = isManager && Natives.managerUAPIVersion < Natives.kernelUAPIVersion,
            kernelUAPIVersion = kernelUAPIVersion,
            managerUAPIVersion = managerUAPIVersion,
            isRootAvailable = isRootAvailable,
            isSafeMode = Natives.isSafeMode,
            isLateLoadMode = Natives.isLateLoadMode,
            checkUpdateEnabled = settingsRepo.checkUpdate,
            latestVersionInfo = LatestVersionInfo(),
            currentManagerVersionCode = managerVersion.versionCode,
            systemInfo = SystemInfo(
                kernelVersion = Os.uname().release,
                managerVersion = "${managerVersion.versionName} (${managerVersion.versionCode}-$managerUAPIVersion)",
                deviceModel = resolveDeviceName(),
                fingerprint = Build.FINGERPRINT,
                selinuxStatus = getSELinuxStatusRaw(),
                seccompStatus = runCatching {
                    Os.prctl(21 /* PR_GET_SECCOMP */, 0, 0, 0, 0)
                }.getOrDefault(-1),
            ),
        )
    }
}
