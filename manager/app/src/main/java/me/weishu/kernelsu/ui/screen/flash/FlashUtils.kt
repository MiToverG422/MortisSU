package me.weishu.kernelsu.ui.screen.flash

import android.content.ContentValues
import android.net.Uri
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.os.Parcelable
import android.provider.MediaStore
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Adb
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.RemoveModerator
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.parcelize.Parcelize
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ksuApp
import me.weishu.kernelsu.ui.util.FlashResult
import me.weishu.kernelsu.ui.util.KpmImageAction
import me.weishu.kernelsu.ui.util.LkmSelection
import me.weishu.kernelsu.ui.util.bootInstallSlot
import me.weishu.kernelsu.ui.util.downloadBoot
import me.weishu.kernelsu.ui.util.extractPackageBootImage
import me.weishu.kernelsu.ui.util.flashAnyKernelZip
import me.weishu.kernelsu.ui.util.flashModule
import me.weishu.kernelsu.ui.util.inactiveBootSlotSuffix
import me.weishu.kernelsu.ui.util.installBoot
import me.weishu.kernelsu.ui.util.installOtaPair
import me.weishu.kernelsu.ui.util.installPreparedBootImage
import me.weishu.kernelsu.ui.util.patchKpmImage
import me.weishu.kernelsu.ui.util.restoreBoot
import me.weishu.kernelsu.ui.util.uninstallPermanently
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.io.path.createTempDirectory
import kotlin.time.Duration.Companion.milliseconds

enum class FlashingStatus {
    FLASHING,
    SUCCESS,
    FAILED
}

enum class UninstallType(val icon: ImageVector, val title: Int, val message: Int) {
    TEMPORARY(
        Icons.Rounded.RemoveModerator,
        R.string.settings_uninstall_temporary,
        R.string.settings_uninstall_temporary_message
    ),
    PERMANENT(
        Icons.Rounded.DeleteForever,
        R.string.settings_uninstall_permanent,
        R.string.settings_uninstall_permanent_message
    ),
    RESTORE_STOCK_IMAGE(
        Icons.Rounded.RestartAlt,
        R.string.settings_restore_stock_image,
        R.string.settings_restore_stock_image_message
    ),
    NONE(Icons.Rounded.Adb, 0, 0)
}

@Parcelize
sealed class FlashIt : Parcelable {
    @Parcelize
    data class FlashBoot(
        val boot: Uri? = null,
        val lkm: LkmSelection,
        val ota: Boolean,
        val partition: String? = null,
        val allowShell: Boolean = false,
        val enableAdb: Boolean = false,
        val backup: Boolean = false,
    ) : FlashIt()

    @Parcelize
    data class DownloadBoot(
        val url: String,
        val partition: String,
        val lkm: LkmSelection,
        val allowShell: Boolean = false,
        val enableAdb: Boolean = false,
        val backup: Boolean = false,
    ) : FlashIt()

    @Parcelize
    data class FlashModules(val uris: List<Uri>) : FlashIt()

    @Parcelize
    data class FlashAnyKernel(val uri: Uri) : FlashIt()

    @Parcelize
    data class PatchKpm(
        val image: Uri?,
        val action: KpmImageAction = KpmImageAction.Patch,
        val ksuStage: FlashIt? = null,
        val installBootOnly: Boolean = false,
    ) : FlashIt() {
        val directBootStage: FlashBoot?
            get() = (ksuStage as? FlashBoot)?.takeIf { it.boot == null }

        val writesBoot: Boolean
            get() = directBootStage != null || (ksuStage == null && installBootOnly && image == null)
    }

    @Parcelize
    data object FlashRestore : FlashIt()

    @Parcelize
    data object FlashUninstall : FlashIt()
}

fun flashModulesSequentially(
    uris: List<Uri>,
    onStdout: (String) -> Unit,
    onStderr: (String) -> Unit
): FlashResult {
    var needsReboot = false
    for (uri in uris) {
        flashModule(uri, onStdout, onStderr).apply {
            needsReboot = needsReboot || showReboot
            if (code != 0) {
                return FlashResult(code, err, needsReboot)
            }
        }
    }
    return FlashResult(0, "", needsReboot)
}

fun flashIt(
    flashIt: FlashIt,
    onStdout: (String) -> Unit,
    onStderr: (String) -> Unit
): FlashResult {
    return when (flashIt) {
        is FlashIt.FlashBoot -> flashIt.processBoot(onStdout, onStderr)

        is FlashIt.DownloadBoot -> flashIt.processDownload(onStdout, onStderr)

        is FlashIt.FlashModules -> {
            flashModulesSequentially(flashIt.uris, onStdout, onStderr)
        }

        is FlashIt.FlashAnyKernel -> {
            flashAnyKernelZip(flashIt.uri, onStdout, onStderr)
        }

        is FlashIt.PatchKpm -> flashIt.processKpm(onStdout, onStderr)

        FlashIt.FlashRestore -> restoreBoot(onStdout, onStderr)
        FlashIt.FlashUninstall -> uninstallPermanently(onStdout, onStderr)
    }
}

private fun FlashIt.FlashBoot.processBoot(
    onStdout: (String) -> Unit,
    onStderr: (String) -> Unit,
    exportOnly: Boolean = false,
    outputFile: File? = null,
): FlashResult = installBoot(
    bootUri = boot,
    lkm = lkm,
    ota = ota,
    partition = partition,
    allowShell = allowShell,
    enableAdb = enableAdb,
    forceBackup = backup,
    onStdout = onStdout,
    onStderr = onStderr,
    exportOnly = exportOnly,
    outputFile = outputFile,
)

private fun FlashIt.DownloadBoot.processDownload(
    onStdout: (String) -> Unit,
    onStderr: (String) -> Unit,
    outputFile: File? = null,
): FlashResult = downloadBoot(
    url = url,
    partition = partition,
    lkm = lkm,
    allowShell = allowShell,
    enableAdb = enableAdb,
    forceBackup = backup,
    onStdout = onStdout,
    onStderr = onStderr,
    outputFile = outputFile,
)

private fun FlashIt.PatchKpm.processKpm(
    onStdout: (String) -> Unit,
    onStderr: (String) -> Unit,
): FlashResult {
    val partition = when (ksuStage) {
        is FlashIt.FlashBoot -> ksuStage.partition
        is FlashIt.DownloadBoot -> ksuStage.partition
        else -> null
    }
    if (ksuStage != null && partition != "boot" && partition != "init_boot") {
        return FlashResult(1, ksuApp.getString(R.string.kpm_boot_target_required), false)
    }
    if (action == KpmImageAction.FollowKernel) {
        return ksuStage?.let { flashIt(it, onStdout, onStderr) } ?: FlashResult(0, "", false)
    }
    if (partition == "boot" && ksuStage != null) {
        if (image != null) return FlashResult(1, ksuApp.getString(R.string.kpm_same_boot_source), false)
        return ksuStage.processSameBoot(action, onStdout, onStderr)
    }

    if (ksuStage is FlashIt.FlashBoot && ksuStage.ota) {
        if (image != null || ksuStage.boot != null) {
            return FlashResult(1, ksuApp.getString(R.string.kpm_ota_install), false)
        }
        return ksuStage.processOtaKpm(action, onStdout, onStderr)
    }

    if (writesBoot) {
        return processCurrentKpm(directBootStage, onStdout, onStderr)
    }

    if (ksuStage != null) {
        onStdout(ksuApp.getString(R.string.kpm_processing_init_boot))
        val result = if (ksuStage is FlashIt.FlashBoot) {
            ksuStage.processBoot(onStdout, onStderr, exportOnly = true)
        } else {
            flashIt(ksuStage, onStdout, onStderr)
        }
        if (result.code != 0) return result
    }

    onStdout(ksuApp.getString(R.string.kpm_processing_boot))
    if (image == null && ksuStage is FlashIt.DownloadBoot) {
        return withKpmWorkDir { workDir ->
            val bootFile = File(workDir, "boot.img")
            onStdout(ksuApp.getString(R.string.kpm_boot_from_package))
            try {
                extractPackageBootImage(ksuStage.url, bootFile, onStdout)
            } catch (e: Exception) {
                return@withKpmWorkDir FlashResult(1, e.localizedMessage.orEmpty(), false)
            }
            patchKpmImage(Uri.fromFile(bootFile), action, onStdout, onStderr)
        }
    }
    return patchKpmImage(image, action, onStdout, onStderr)
}

private fun FlashIt.PatchKpm.processCurrentKpm(
    initBootStage: FlashIt.FlashBoot?,
    onStdout: (String) -> Unit,
    onStderr: (String) -> Unit,
): FlashResult = withKpmWorkDir { workDir ->
    val slot = bootInstallSlot(ota = false)
        ?: return@withKpmWorkDir FlashResult(1, ksuApp.getString(R.string.kpm_boot_slot_unavailable), false)
    val initBoot = initBootStage?.let {
        val output = File(workDir, "init_boot.img")
        onStdout(ksuApp.getString(R.string.kpm_processing_init_boot))
        val result = it.processBoot(onStdout, onStderr, outputFile = output)
        if (result.code != 0) return@withKpmWorkDir result
        if (output.length() == 0L) {
            return@withKpmWorkDir FlashResult(1, ksuApp.getString(R.string.kpm_image_unreadable), false)
        }
        output
    }

    val boot = File(workDir, "boot.img")
    onStdout(ksuApp.getString(R.string.kpm_processing_boot))
    val result = patchKpmImage(image, action, onStdout, onStderr, outputFile = boot, slotSuffix = slot)
    if (result.code != 0) return@withKpmWorkDir result

    val message = if (initBoot == null) R.string.kpm_installing_final_boot else R.string.kpm_installing_boot_pair
    onStdout(ksuApp.getString(message))
    installPreparedBootImage(
        slot,
        boot,
        ota = false,
        onStdout = onStdout,
        onStderr = onStderr,
        initBoot = initBoot,
        refreshKsu = initBoot != null,
    )
}

private fun FlashIt.processSameBoot(
    action: KpmImageAction,
    onStdout: (String) -> Unit,
    onStderr: (String) -> Unit,
): FlashResult = withKpmWorkDir { workDir ->
    val localInstall = (this as? FlashIt.FlashBoot)?.takeIf { it.boot == null }
    val targetSlot = localInstall?.let {
        bootInstallSlot(it.ota)
            ?: return@withKpmWorkDir FlashResult(1, ksuApp.getString(R.string.kpm_boot_slot_unavailable), false)
    }
    val ksuImage = File(workDir, "ksu-boot.img")
    onStdout(ksuApp.getString(R.string.kpm_processing_ksu_boot))
    val first = when (this) {
        is FlashIt.FlashBoot -> processBoot(onStdout, onStderr, exportOnly = true, outputFile = ksuImage)
        is FlashIt.DownloadBoot -> processDownload(onStdout, onStderr, outputFile = ksuImage)
        else -> return@withKpmWorkDir FlashResult(1, ksuApp.getString(R.string.kpm_boot_target_required), false)
    }
    if (first.code != 0) return@withKpmWorkDir first
    if (ksuImage.length() == 0L) {
        return@withKpmWorkDir FlashResult(1, ksuApp.getString(R.string.kpm_image_unreadable), false)
    }

    onStdout(ksuApp.getString(R.string.kpm_processing_boot))
    val finalImage = File(workDir, "boot.img")
    val second = patchKpmImage(
        Uri.fromFile(ksuImage),
        action,
        onStdout,
        onStderr,
        outputFile = finalImage.takeIf { localInstall != null },
    )
    if (second.code != 0 || targetSlot == null) {
        return@withKpmWorkDir second
    }

    onStdout(ksuApp.getString(R.string.kpm_installing_final_boot))
    installPreparedBootImage(targetSlot, finalImage, localInstall.ota, onStdout, onStderr)
}

private fun FlashIt.FlashBoot.processOtaKpm(
    action: KpmImageAction,
    onStdout: (String) -> Unit,
    onStderr: (String) -> Unit,
): FlashResult = withKpmWorkDir { workDir ->
    val slotSuffix = inactiveBootSlotSuffix()
        ?: return@withKpmWorkDir FlashResult(1, ksuApp.getString(R.string.kpm_ota_unavailable), false)
    val initBoot = File(workDir, "init_boot.img")
    val boot = File(workDir, "boot.img")

    onStdout(ksuApp.getString(R.string.kpm_processing_init_boot))
    val first = processBoot(onStdout, onStderr, exportOnly = true, outputFile = initBoot)
    if (first.code != 0) return@withKpmWorkDir first
    if (initBoot.length() == 0L) {
        return@withKpmWorkDir FlashResult(1, ksuApp.getString(R.string.kpm_image_unreadable), false)
    }

    onStdout(ksuApp.getString(R.string.kpm_processing_boot))
    val second = patchKpmImage(
        image = null,
        action = action,
        onStdout = onStdout,
        onStderr = onStderr,
        ota = true,
        outputFile = boot,
        slotSuffix = slotSuffix,
    )
    if (second.code != 0) return@withKpmWorkDir second

    installOtaPair(slotSuffix, initBoot, boot, onStdout, onStderr)
}

private fun withKpmWorkDir(run: (File) -> FlashResult): FlashResult = try {
    val workDir = createTempDirectory(ksuApp.cacheDir.toPath(), "ksu-kpm-").toFile()
    try {
        run(workDir)
    } finally {
        workDir.deleteRecursively()
    }
} catch (e: IOException) {
    FlashResult(1, e.localizedMessage.orEmpty(), false)
} catch (e: SecurityException) {
    FlashResult(1, e.localizedMessage.orEmpty(), false)
}

@Composable
fun FlashEffect(
    flashIt: FlashIt,
    text: String,
    logContent: StringBuilder,
    onTextUpdate: (String) -> Unit,
    onShowRebootChange: (Boolean) -> Unit,
    onFlashingStatusChange: (FlashingStatus) -> Unit,
    enabled: Boolean = true
) {
    LaunchedEffect(enabled) {
        if (!enabled || text.isNotEmpty()) {
            return@LaunchedEffect
        }
        var currentText = text
        val mainHandler = Handler(Looper.getMainLooper())
        val keepBothStages = flashIt is FlashIt.PatchKpm && flashIt.ksuStage != null
        val clearScreen = "\u001b[H\u001b[J"
        fun appendOutput(rawLine: String, showInProgress: Boolean) {
            val line = if (keepBothStages) rawLine.removePrefix(clearScreen) else rawLine
            synchronized(logContent) {
                logContent.append(line).append("\n")
                if (showInProgress) {
                    if (line.startsWith(clearScreen)) {
                        currentText = "${line.removePrefix(clearScreen)}\n"
                    } else {
                        currentText += "$line\n"
                    }
                    mainHandler.post { onTextUpdate(currentText) }
                }
            }
        }
        withContext(Dispatchers.IO) {
            flashIt(
                flashIt,
                onStdout = { appendOutput(it, showInProgress = true) },
                onStderr = { appendOutput(it, showInProgress = keepBothStages) },
            ).apply {
                if (code != 0) {
                    appendOutput("Error code: $code.\n $err Please save and check the log.", showInProgress = true)
                }
                if (showReboot) {
                    currentText += "\n\n\n"
                    mainHandler.post {
                        onTextUpdate(currentText)
                        onShowRebootChange(true)
                    }
                }
                mainHandler.post {
                    onFlashingStatusChange(if (code == 0) FlashingStatus.SUCCESS else FlashingStatus.FAILED)
                }
            }
        }
    }
}

fun saveLog(
    logContent: StringBuilder,
    scope: CoroutineScope,
    showMessage: (String) -> Unit
): () -> Unit {
    return {
        scope.launch {
            val snapshot = synchronized(logContent) { logContent.toString() }
            val result = withContext(Dispatchers.IO) { runCatching { exportFlashLog(snapshot) } }
            val fileName = result.getOrNull()
            showMessage(
                if (fileName != null) ksuApp.getString(R.string.kpm_log_saved, fileName)
                else ksuApp.getString(R.string.kpm_log_save_failed),
            )
        }
    }
}

private fun exportFlashLog(content: String): String {
    val date = SimpleDateFormat("yyyy-MM-dd-HH-mm-ss-SSS", Locale.ROOT).format(Date())
    val fileName = "KernelSU_install_log_$date.log"
    val resolver = ksuApp.contentResolver
    val values = ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
        put(MediaStore.MediaColumns.MIME_TYPE, "text/plain")
        put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
        put(MediaStore.MediaColumns.IS_PENDING, 1)
    }
    val downloads = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
    val uri = resolver.insert(downloads, values) ?: throw IOException("Unable to create log file")
    try {
        val stream = resolver.openOutputStream(uri) ?: throw IOException("Unable to open log file")
        stream.bufferedWriter().use { it.write(content) }
        values.clear()
        values.put(MediaStore.MediaColumns.IS_PENDING, 0)
        check(resolver.update(uri, values, null, null) == 1) { "Unable to publish log file" }
        return fileName
    } catch (e: Exception) {
        runCatching { resolver.delete(uri, null, null) }.exceptionOrNull()?.let(e::addSuppressed)
        throw e
    }
}

private const val JAILBREAK_WARNING_COUNTDOWN = 10

@Composable
internal fun rememberJailbreakWarningCountdown(show: Boolean): Int {
    var countdown by remember { mutableIntStateOf(JAILBREAK_WARNING_COUNTDOWN) }
    LaunchedEffect(show) {
        if (show) {
            countdown = JAILBREAK_WARNING_COUNTDOWN
            while (countdown > 0) {
                delay(1000.milliseconds)
                countdown--
            }
        }
    }
    return countdown
}

@Composable
fun JailbreakFlashWarningDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val countdown = rememberJailbreakWarningCountdown(show = true)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(android.R.string.dialog_alert_title)) },
        text = {
            Text(
                stringResource(R.string.jailbreak_flash_warning),
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                enabled = countdown == 0
            ) {
                Text(
                    if (countdown > 0)
                        stringResource(R.string.jailbreak_flash_warning_countdown, countdown)
                    else
                        stringResource(R.string.install_next)
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(android.R.string.cancel))
            }
        }
    )
}
