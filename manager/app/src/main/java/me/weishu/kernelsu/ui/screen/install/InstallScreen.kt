package me.weishu.kernelsu.ui.screen.install

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.repository.SettingsRepositoryImpl
import me.weishu.kernelsu.getKernelVersion
import me.weishu.kernelsu.ui.LocalUiMode
import me.weishu.kernelsu.ui.UiMode
import me.weishu.kernelsu.ui.component.choosekmidialog.ChooseKmiDialog
import me.weishu.kernelsu.ui.component.dialog.DownloadDialog
import me.weishu.kernelsu.ui.component.dialog.rememberLoadingDialog
import me.weishu.kernelsu.ui.navigation3.LocalNavigator
import me.weishu.kernelsu.ui.navigation3.Route
import me.weishu.kernelsu.ui.screen.flash.FlashIt
import me.weishu.kernelsu.ui.util.KPM_UI_ENABLED
import me.weishu.kernelsu.ui.util.LkmSelection
import me.weishu.kernelsu.ui.util.KpmBackend
import me.weishu.kernelsu.ui.util.KpmImageAction
import me.weishu.kernelsu.ui.util.KpmImageInfo
import me.weishu.kernelsu.ui.util.bootImagePartition
import me.weishu.kernelsu.ui.util.getAvailablePartitions
import me.weishu.kernelsu.ui.util.getCurrentKmi
import me.weishu.kernelsu.ui.util.getDefaultPartition
import me.weishu.kernelsu.ui.util.getFileName
import me.weishu.kernelsu.ui.util.getKpmBackend
import me.weishu.kernelsu.ui.util.getSlotSuffix
import me.weishu.kernelsu.ui.util.inspectKpmImage
import me.weishu.kernelsu.ui.util.isAbDevice
import me.weishu.kernelsu.ui.util.probeRemoteBootPartitions
import me.weishu.kernelsu.ui.util.rootAvailable
import top.yukonga.miuix.kmp.basic.SnackbarHostState as MiuixSnackbarHostState

@Composable
fun InstallScreen(openKpm: Boolean = false) {
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val snackbarHost = remember { SnackbarHostState() }
    val miuixSnackbarHost = remember { MiuixSnackbarHostState() }
    val uiMode = LocalUiMode.current
    val scope = rememberCoroutineScope()
    val resources = LocalResources.current
    var probeJob by remember { mutableStateOf<Job?>(null) }
    val loadingDialog = rememberLoadingDialog()

    var installMethod by rememberSaveable { mutableStateOf<InstallMethod?>(null) }
    var downloadDialogShown by rememberSaveable { mutableStateOf(false) }
    var remotePartitions by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var remotePartitionSelectionIndex by rememberSaveable { mutableIntStateOf(0) }
    var lkmSelection by rememberSaveable { mutableStateOf<LkmSelection>(LkmSelection.KmiNone) }
    var selectedLocalPartition by rememberSaveable { mutableStateOf<String?>(null) }
    val showChooseKmiDialog = rememberSaveable { mutableStateOf(false) }
    var advancedOptionsShown by rememberSaveable { mutableStateOf(false) }
    var allowShell by rememberSaveable { mutableStateOf(false) }
    var enableAdb by rememberSaveable { mutableStateOf(false) }
    var forceBackup by rememberSaveable { mutableStateOf(false) }

    val settings = remember { SettingsRepositoryImpl() }
    var autoExtractKpmBoot by remember { mutableStateOf(settings.autoExtractKpmBoot) }
    var kpmImage by rememberSaveable { mutableStateOf<Uri?>(null) }
    var selectedKpmAction by rememberSaveable {
        mutableStateOf(if (openKpm) KpmImageAction.Patch else KpmImageAction.FollowKernel)
    }
    val showKpmOptions = KPM_UI_ENABLED && installMethod !is InstallMethod.AnyKernel
    val kpmAction = if (showKpmOptions) selectedKpmAction else KpmImageAction.FollowKernel
    val isKpmSelected = kpmAction != KpmImageAction.FollowKernel
    val isOta = installMethod is InstallMethod.DirectInstallToInactiveSlot
    val isDirectInstall = installMethod is InstallMethod.DirectInstall || isOta

    val currentKmi by produceState(initialValue = "") { value = getCurrentKmi() }
    val partitions by produceState(initialValue = emptyList()) { value = getAvailablePartitions() }
    val defaultPartition by produceState(initialValue = "") { value = getDefaultPartition() }
    val rootAvailable by produceState(initialValue = false) { value = rootAvailable() }
    val isAbDevice by produceState(initialValue = false) { value = isAbDevice() }
    val isGkiDevice by produceState(initialValue = false) { value = getKernelVersion().isGKI() }

    val selectFileTip = stringResource(id = R.string.select_file_tip, defaultPartition)
    val selectFileTipNoGki = stringResource(id = R.string.select_file_tip_nogki)
    val downloadFileMsg = stringResource(id = R.string.download_dialog_msg)
    val installMethodOptions = remember(rootAvailable, isAbDevice, isGkiDevice, selectFileTip, selectFileTipNoGki, downloadFileMsg) {
        buildList {
            add(InstallMethod.SelectFile(summary = if (isGkiDevice) selectFileTip else selectFileTipNoGki))
            add(InstallMethod.DownloadFile(summary = downloadFileMsg))
            if (rootAvailable && isGkiDevice) {
                add(InstallMethod.DirectInstall)
                if (isAbDevice) add(InstallMethod.DirectInstallToInactiveSlot)
            }
            if (rootAvailable) add(InstallMethod.AnyKernel())
        }
    }

    val slotSuffix by produceState(initialValue = "", isOta) { value = getSlotSuffix(isOta) }
    val partitionSelectionIndex = selectedLocalPartition?.let(partitions::indexOf)?.takeIf { it >= 0 }
        ?: partitions.indexOf(defaultPartition).coerceAtLeast(0)

    val displayPartitions = remember(partitions, defaultPartition) {
        partitions.map { name -> if (defaultPartition == name) "$name (default)" else name }
    }
    val remoteDisplayPartitions = remember(remotePartitions, defaultPartition) {
        remotePartitions.map { name -> if (defaultPartition == name) "$name (default)" else name }
    }

    val localBootImage = (installMethod as? InstallMethod.SelectFile)?.uri
    val localBootDetails by produceState<Pair<Uri, String?>?>(null, localBootImage, isKpmSelected) {
        value = if (isKpmSelected && localBootImage != null) {
            localBootImage to withContext(Dispatchers.IO) { bootImagePartition(localBootImage) }
        } else {
            null
        }
    }
    val selectedLocalImage = localBootDetails?.takeIf { it.first == localBootImage }
    val selectedPartition = partitions.getOrNull(partitionSelectionIndex)
    val ksuTarget = when (val method = installMethod) {
        is InstallMethod.SelectFile -> selectedLocalImage?.second
        is InstallMethod.DownloadFile -> method.partition
        InstallMethod.DirectInstall, InstallMethod.DirectInstallToInactiveSlot -> selectedPartition
        else -> null
    }
    val sameBoot = isKpmSelected && ksuTarget == "boot"
    val combinesInitBoot = isKpmSelected && ksuTarget == "init_boot"
    val bootTargetReady = installMethod == null || sameBoot || combinesInitBoot
    val showAutoExtract = !sameBoot && !isOta && installMethod !is InstallMethod.DownloadFile
    val kpmFromPackage = combinesInitBoot && installMethod is InstallMethod.DownloadFile && "boot" in remotePartitions
    val checkBootDevice = isOta || showAutoExtract || (sameBoot && isDirectInstall)
    var kpmBackend by remember(isOta, checkBootDevice) { mutableStateOf<KpmBackend?>(null) }
    val canInspectKpmImage = isKpmSelected && bootTargetReady && !sameBoot && kpmBackend?.canPatch == true &&
        !isOta && !kpmFromPackage && !(showAutoExtract && autoExtractKpmBoot && kpmBackend?.canAutoExtract == true)
    LifecycleResumeEffect(isKpmSelected, isOta, checkBootDevice) {
        val job = if (isKpmSelected) scope.launch {
            kpmBackend = getKpmBackend(checkAutoExtract = checkBootDevice, ota = isOta)
        } else null
        onPauseOrDispose { job?.cancel() }
    }
    val kpmImageDetails by produceState<Pair<Uri, KpmImageInfo?>?>(null, kpmImage, canInspectKpmImage) {
        val image = kpmImage
        if (image != null && canInspectKpmImage) value = image to inspectKpmImage(image)
    }
    val kpmImageName by produceState<String?>(null, kpmImage, showKpmOptions) {
        value = kpmImage?.takeIf { showKpmOptions }?.let { uri ->
            withContext(Dispatchers.IO) {
                runCatching { uri.getFileName(context) }.getOrNull() ?: uri.lastPathSegment ?: "boot.img"
            }
        }
    }
    val selectedKpmImageDetails = kpmImageDetails?.takeIf { it.first == kpmImage }
    val kpm = KpmInstallUiState(
        action = kpmAction,
        backend = kpmBackend,
        autoExtract = autoExtractKpmBoot,
        showAutoExtract = showAutoExtract,
        imageName = kpmImageName,
        imageInfo = selectedKpmImageDetails?.second,
        checkingImage = canInspectKpmImage && kpmImage != null && selectedKpmImageDetails == null,
        combinesInitBoot = combinesInitBoot,
        sameBoot = sameBoot,
        directInstall = isDirectInstall,
        standalone = installMethod == null,
        bootTargetReady = bootTargetReady,
        requireBootTarget = isKpmSelected && !bootTargetReady && (localBootImage == null || selectedLocalImage != null),
        ota = isOta,
        fromPackage = kpmFromPackage,
    )

    fun showMessage(message: String) {
        scope.launch {
            when (uiMode) {
                UiMode.Material -> snackbarHost.showSnackbar(message)
                UiMode.Miuix -> miuixSnackbarHost.showSnackbar(message)
                UiMode.Coui -> android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_LONG).show()
            }
        }
    }

    val onInstall = install@{
        if (isKpmSelected && !kpm.canStart) return@install
        val method = installMethod
        val kernelOperation = when (method) {
            null -> null
            is InstallMethod.AnyKernel -> FlashIt.FlashAnyKernel(method.uri ?: return@install)
            is InstallMethod.DownloadFile -> FlashIt.DownloadBoot(
                url = method.url ?: return@install,
                partition = method.partition ?: return@install,
                lkm = lkmSelection,
                allowShell = allowShell,
                enableAdb = enableAdb,
                backup = forceBackup,
            )
            else -> FlashIt.FlashBoot(
                boot = (method as? InstallMethod.SelectFile)?.uri,
                lkm = lkmSelection,
                ota = isOta,
                partition = if (isKpmSelected) ksuTarget else selectedPartition,
                allowShell = allowShell,
                enableAdb = enableAdb,
                backup = method is InstallMethod.SelectFile && forceBackup,
            )
        }
        val operation = if (isKpmSelected) {
            val image = if (sameBoot || kpm.useAutomaticSource) null else kpmImage ?: return@install
            FlashIt.PatchKpm(
                image = image,
                action = kpmAction,
                ksuStage = kernelOperation,
                installBootOnly = kpm.installsBootOnly,
            )
        } else {
            kernelOperation ?: return@install
        }
        navigator.push(Route.Flash(operation))
    }

    ChooseKmiDialog(
        show = showChooseKmiDialog.value,
        onDismissRequest = { showChooseKmiDialog.value = false },
        onSelected = { kmi ->
            kmi?.let {
                lkmSelection = LkmSelection.KmiString(it)
                onInstall()
            }
        }
    )

    DownloadDialog(
        show = downloadDialogShown,
        onConfirm = { url ->
            downloadDialogShown = false
            probeJob?.cancel()
            probeJob = scope.launch {
                try {
                    loadingDialog.showLoading()
                    val result = probeRemoteBootPartitions(url)
                    if (result.partitions.isEmpty()) {
                        showMessage(resources.getString(R.string.download_no_boot_partition))
                    } else {
                        val defaultIdx = result.partitions.indexOf(defaultPartition).coerceAtLeast(0)
                        remotePartitions = result.partitions
                        remotePartitionSelectionIndex = defaultIdx
                        installMethod = InstallMethod.DownloadFile(
                            url = url,
                            partition = result.partitions[defaultIdx],
                            summary = downloadFileMsg,
                        )
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    showMessage(
                        resources.getString(R.string.download_probe_failed, e.message ?: "")
                    )
                } finally {
                    loadingDialog.hide()
                }
            }
        },
        onDismiss = { downloadDialogShown = false }
    )

    val selectLkmLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        if (it.resultCode == Activity.RESULT_OK) {
            it.data?.data?.let { uri ->
                if (isKoFile(context, uri)) {
                    lkmSelection = LkmSelection.LkmUri(uri)
                } else {
                    lkmSelection = LkmSelection.KmiNone
                    showMessage(resources.getString(R.string.install_only_support_ko_file))
                }
            }
        }
    }
    val selectImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        if (it.resultCode == Activity.RESULT_OK) {
            it.data?.data?.let { uri ->
                installMethod = InstallMethod.SelectFile(uri, summary = if (isGkiDevice) selectFileTip else selectFileTipNoGki)
            }
        }
    }
    val selectAnyKernelLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        if (it.resultCode == Activity.RESULT_OK) {
            it.data?.data?.let { uri -> installMethod = InstallMethod.AnyKernel(uri) }
        }
    }
    val selectKpmLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            kpmImage = uri
        }
    }

    val state = InstallUiState(
        installMethod = installMethod,
        lkmSelection = lkmSelection,
        partitionSelectionIndex = partitionSelectionIndex,
        displayPartitions = displayPartitions,
        remoteDisplayPartitions = remoteDisplayPartitions,
        remotePartitionSelectionIndex = remotePartitionSelectionIndex,
        currentKmi = currentKmi,
        slotSuffix = slotSuffix,
        installMethodOptions = installMethodOptions,
        canSelectPartition = installMethod is InstallMethod.DirectInstall ||
            installMethod is InstallMethod.DirectInstallToInactiveSlot ||
            installMethod is InstallMethod.DownloadFile,
        showInstallOptions = installMethod != null && installMethod !is InstallMethod.AnyKernel,
        advancedOptionsShown = advancedOptionsShown,
        allowShell = allowShell,
        enableAdb = enableAdb,
        forceBackup = forceBackup,
        canForceBackup = installMethod is InstallMethod.SelectFile,
        showKpmOptions = showKpmOptions,
        kpm = kpm,
    )
    val actions = InstallScreenActions(
        onBack = dropUnlessResumed { navigator.pop() },
        onSelectMethod = { method -> installMethod = method },
        onDownloadFile = { downloadDialogShown = true },
        onSelectBootImage = {
            selectImageLauncher.launch(Intent(Intent.ACTION_GET_CONTENT).apply { type = "application/octet-stream" })
        },
        onSelectKpmImage = { selectKpmLauncher.launch(arrayOf("*/*")) },
        onSelectKpmAction = { action -> selectedKpmAction = action },
        onToggleKpmAutoExtract = { enabled ->
            settings.autoExtractKpmBoot = enabled
            autoExtractKpmBoot = enabled
        },
        onSelectAnyKernel = {
            selectAnyKernelLauncher.launch(Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "application/zip"
                putExtra(
                    Intent.EXTRA_MIME_TYPES,
                    arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream")
                )
                addCategory(Intent.CATEGORY_OPENABLE)
            })
        },
        onUploadLkm = {
            selectLkmLauncher.launch(Intent(Intent.ACTION_GET_CONTENT).apply { type = "application/octet-stream" })
        },
        onClearLkm = { lkmSelection = LkmSelection.KmiNone },
        onSelectPartition = { index ->
            val method = installMethod
            if (method is InstallMethod.DownloadFile) {
                remotePartitionSelectionIndex = index
                installMethod = method.copy(partition = remotePartitions.getOrNull(index))
            } else {
                selectedLocalPartition = partitions.getOrNull(index)
            }
        },
        onNext = next@{
            if (!state.canContinue) return@next
            val isLkmSelected = lkmSelection != LkmSelection.KmiNone
            val isKmiUnknown = currentKmi.isBlank()
            val isKmiUnresolved = when (installMethod) {
                // The download flow extracts the KMI itself; no manual
                // selection needed.
                is InstallMethod.DownloadFile -> false
                is InstallMethod.AnyKernel -> false
                null -> false
                is InstallMethod.SelectFile -> true
                else -> isKmiUnknown
            }
            if (!isLkmSelected && isKmiUnresolved) {
                showChooseKmiDialog.value = true
            } else {
                onInstall()
            }
        },
        onAdvancedOptionsClicked = {
            advancedOptionsShown = !advancedOptionsShown
        },
        onSelectAllowShell = {
            allowShell = it
        },
        onSelectEnableAdb = {
            enableAdb = it
        },
        onSelectForceBackup = {
            forceBackup = it
        }
    )

    when (LocalUiMode.current) {
        UiMode.Miuix -> InstallScreenMiuix(state, actions, miuixSnackbarHost)
        UiMode.Material -> InstallScreenMaterial(state, actions, snackbarHost)
        UiMode.Coui -> InstallScreenCoui(state, actions)
    }
}
