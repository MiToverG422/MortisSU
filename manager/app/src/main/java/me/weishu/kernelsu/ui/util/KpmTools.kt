package me.weishu.kernelsu.ui.util

import android.content.ContentValues
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import androidx.annotation.StringRes
import com.topjohnwu.superuser.Shell
import com.topjohnwu.superuser.ShellUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ksuApp
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.io.path.createTempDirectory

internal const val KPM_UI_ENABLED = false

internal val kpatchClient: File
    get() = File(ksuApp.applicationInfo.nativeLibraryDir, "libmortis_kpatch.so")
internal val kptools: File
    get() = File(ksuApp.applicationInfo.nativeLibraryDir, "libmortis_kptools.so")
private const val KPIMG_ASSET = "kpatch-next/kpimg"
private const val KPM_VERSION_ASSET = "kpatch-next/VERSION"
private const val MORTIS_VERSION_PREFIX = "mortis_kpm_version="
private val mortisVersionPattern = Regex("[0-9]{1,3}\\.[0-9]{1,3}\\.[0-9]{1,3}")

enum class KpmImageAction {
    FollowKernel,
    Patch,
    Unpatch,
}

internal enum class KpmStatus(@get:StringRes val message: Int) {
    Unsupported(R.string.kpm_arch_unsupported),
    RootRequired(R.string.kpm_root_required),
    Inactive(R.string.kpm_kernel_inactive),
    Active(R.string.kpm_kernel_active),
}

internal data class KpmBackend(
    val status: KpmStatus,
    val canPatch: Boolean = false,
    val canAutoExtract: Boolean = false,
    val version: String? = null,
) {
    val canManagePlugins: Boolean
        get() = status == KpmStatus.Active || status == KpmStatus.Inactive
}

internal data class KpmImageInfo(
    val patched: Boolean,
    val embeddedModules: List<String>,
    val mortisVersion: String?,
)

internal fun Shell.kpmQuery(cmd: String): Shell.Result = newJob()
    .add(cmd)
    .to(ArrayList<String>(), ArrayList<String>())
    .exec()

internal fun Shell.probeKpmBackend(checkAutoExtract: Boolean = true, ota: Boolean = false): KpmBackend {
    if (!kpatchClient.canExecute() || !kptools.canExecute()) return KpmBackend(KpmStatus.Unsupported)
    val canPatch = File(getKsuDaemonPath()).canExecute()
    if (!isRoot) return KpmBackend(KpmStatus.RootRequired, canPatch = canPatch)
    val hello = kpmQuery("${kpatchClient.path.shellQuote()} hello")
    val active = hello.isSuccess && hello.out.any { it.isNotBlank() }
    return KpmBackend(
        status = if (active) KpmStatus.Active else KpmStatus.Inactive,
        canPatch = canPatch,
        canAutoExtract = checkAutoExtract && canPatch && kpmBootDevice(ota) != null,
    )
}

internal suspend fun getKpmBackend(checkAutoExtract: Boolean = true, ota: Boolean = false): KpmBackend = withContext(Dispatchers.IO) {
    val shell = getRootShell()
    val backend = shell.probeKpmBackend(checkAutoExtract, ota)
    if (backend.status != KpmStatus.Active) return@withContext backend

    val client = kpatchClient.path.shellQuote()
    val mortisVersion = shell.kpmQuery("$client mortisver").readPackedKpmVersion()
    val version = mortisVersion?.let { "MortisSU KPM $it" }
        ?: shell.kpmQuery("$client kpver").readPackedKpmVersion()
    backend.copy(version = version)
}

private fun Shell.Result.readPackedKpmVersion(): String? {
    if (!isSuccess) return null
    // A version is three bytes. An errno printed as unsigned hex is outside that range.
    val packedVersion = out.singleOrNull()?.trim()?.toIntOrNull(16)
        ?.takeIf { it in 1..0xFFFFFF }
        ?: return null
    val major = packedVersion ushr 16
    val minor = (packedVersion ushr 8) and 0xFF
    val patch = packedVersion and 0xFF
    return "$major.$minor.$patch"
}

private fun Shell.kpmBootDevice(ota: Boolean, slotSuffix: String? = null): String? {
    val currentSuffix = ShellUtils.fastCmd(this, "getprop ro.boot.slot_suffix").trim().ifEmpty {
        when (val slot = ShellUtils.fastCmd(this, "getprop ro.boot.slot").trim()) {
            "a", "b" -> "_$slot"
            else -> slot
        }
    }
    val suffix = when (currentSuffix) {
        "_a" -> if (ota) "_b" else "_a"
        "_b" -> if (ota) "_a" else "_b"
        "" -> if (ota) return null else ""
        else -> return null
    }
    if (slotSuffix != null && slotSuffix != suffix.ifEmpty { "none" }) return null
    return listOf("/dev/block/by-name/boot$suffix", "/dev/block/bootdevice/by-name/boot$suffix")
        .firstOrNull { ShellUtils.fastCmdResult(this, "test -b ${it.shellQuote()}") }
}

internal suspend fun inspectKpmImage(image: Uri): KpmImageInfo? = withContext(Dispatchers.IO) {
    try {
        Shell.Builder.create().build("/system/bin/sh").use { shell ->
            withKpmBootFile(image) { workDir, input ->
                shell.unpackKpmBoot(workDir, input)
                shell.readKpmImageInfo(workDir)
            }
        }
    } catch (_: IOException) {
        null
    } catch (_: SecurityException) {
        null
    }
}

internal fun patchKpmImage(
    image: Uri?,
    action: KpmImageAction,
    onStdout: (String) -> Unit,
    onStderr: (String) -> Unit,
    ota: Boolean = false,
    outputFile: File? = null,
    slotSuffix: String? = null,
): FlashResult {
    if (action == KpmImageAction.FollowKernel) return FlashResult(0, "", false)
    val unpatch = action == KpmImageAction.Unpatch
    return try {
        val backend = getRootShell().probeKpmBackend(checkAutoExtract = image == null, ota = ota)
        if (!backend.canPatch || (image == null && !backend.canAutoExtract)) {
            return FlashResult(1, ksuApp.getString(R.string.kpm_source_unavailable), false)
        }
        if (image == null) onStdout(ksuApp.getString(R.string.kpm_extracting_image))
        Shell.Builder.create().build("/system/bin/sh").use { shell ->
            withKpmBootFile(image, ota, slotSuffix) { workDir, input ->
                onStdout(ksuApp.getString(R.string.kpm_checking_image))
                shell.unpackKpmBoot(workDir, input)
                val info = shell.readKpmImageInfo(workDir)
                info.embeddedModules.forEach(onStdout)
                val mortisVersion = if (unpatch) null else {
                    ksuApp.assets.open(KPM_VERSION_ASSET).bufferedReader().use { it.readText().trim() }
                        .takeIf(mortisVersionPattern::matches)
                        ?: throw IOException(ksuApp.getString(R.string.kpm_source_unavailable))
                }
                val operation = if (unpatch) {
                    if (!info.patched) throw IOException(ksuApp.getString(R.string.kpm_image_not_patched))
                    onStdout(ksuApp.getString(R.string.kpm_unpatching_image))
                    "-u -i kernel -o kernel.updated"
                } else {
                    if (info.patched) throw IOException(ksuApp.getString(R.string.kpm_image_already_patched))
                    val config = shell.kpmQuery(kpmToolCommand(workDir, "-i kernel -f"))
                    if (config.out.any { it.trim() == "CONFIG_KPM=y" }) {
                        throw IOException(ksuApp.getString(R.string.kpm_image_builtin))
                    }
                    onStdout(ksuApp.getString(R.string.kpm_patching_image))
                    onStdout("MortisSU KPM $mortisVersion")
                    val payload = File(workDir, "kpimg")
                    ksuApp.assets.open(KPIMG_ASSET).use { src -> payload.outputStream().use { src.copyTo(it) } }
                    "-p -i kernel -k kpimg -o kernel.updated -a ${"$MORTIS_VERSION_PREFIX$mortisVersion".shellQuote()}"
                }
                val output = File(workDir, "boot-updated.img")
                val daemon = getKsuDaemonPath().shellQuote()
                val patch = shell.execWithOutput(
                    """(
                        |    cd ${workDir.path.shellQuote()} &&
                        |    export TMPDIR=${workDir.path.shellQuote()} &&
                        |    ${kptools.path.shellQuote()} $operation &&
                        |    $daemon boot-info repack-kernel ${input.path.shellQuote()} kernel.updated ${output.path.shellQuote()} &&
                        |    $daemon boot-info unpack-kernel ${output.path.shellQuote()} kernel.verified &&
                        |    cmp kernel.updated kernel.verified
                        |)""".trimMargin(),
                    onStdout,
                    onStderr,
                )
                if (patch.isSuccess) {
                    val verified = shell.readKpmImageInfo(workDir, "kernel.verified")
                    if (verified.patched != !unpatch || verified.mortisVersion != mortisVersion) {
                        onStderr("KPM output metadata does not match the selected operation")
                        throw IOException(ksuApp.getString(R.string.kpm_image_unreadable))
                    }
                    if (outputFile == null) {
                        val fileName = exportKpmImage(output, unpatch)
                        onStdout(ksuApp.getString(R.string.kpm_image_saved, fileName))
                    } else {
                        Files.move(output.toPath(), outputFile.toPath())
                        onStdout(ksuApp.getString(R.string.kpm_image_prepared))
                    }
                    FlashResult(0, "", false)
                } else {
                    FlashResult(patch, false)
                }
            }
        }
    } catch (e: IOException) {
        FlashResult(1, e.message.orEmpty(), false)
    } catch (e: SecurityException) {
        FlashResult(1, e.message.orEmpty(), false)
    }
}

private fun <T> withKpmBootFile(
    image: Uri?,
    ota: Boolean = false,
    slotSuffix: String? = null,
    use: (File, File) -> T,
): T {
    val workDir = createTempDirectory(ksuApp.cacheDir.toPath(), "kpm-").toFile()
    val input = File(workDir, "boot.img")
    try {
        if (image == null) {
            input.createNewFile()
            val shell = getRootShell()
            val device = shell.kpmBootDevice(ota, slotSuffix)
            if (!shell.isRoot || device == null ||
                !ShellUtils.fastCmdResult(shell, "cat ${device.shellQuote()} > ${input.path.shellQuote()}")
            ) {
                throw IOException(ksuApp.getString(R.string.kpm_extract_failed))
            }
        } else {
            val stream = ksuApp.contentResolver.openInputStream(image)
                ?: throw IOException(ksuApp.getString(R.string.kpm_image_unreadable))
            stream.use { source -> input.outputStream().use { target -> source.copyTo(target) } }
        }
        return use(workDir, input)
    } finally {
        workDir.deleteRecursively()
    }
}

private fun Shell.unpackKpmBoot(workDir: File, input: File) {
    val kernel = File(workDir, "kernel")
    val result = kpmQuery(
        "${getKsuDaemonPath().shellQuote()} boot-info unpack-kernel ${input.path.shellQuote()} ${kernel.path.shellQuote()}"
    )
    if (!result.isSuccess) throw IOException(ksuApp.getString(R.string.kpm_image_unreadable))
}

private fun kpmToolCommand(workDir: File, args: String): String =
    "(cd ${workDir.path.shellQuote()} && TMPDIR=${workDir.path.shellQuote()} ${kptools.path.shellQuote()} $args)"

private fun Shell.readKpmImageInfo(workDir: File, kernelName: String = "kernel"): KpmImageInfo {
    val result = kpmQuery(kpmToolCommand(workDir, "-i ${kernelName.shellQuote()} -l"))
    if (!result.isSuccess) throw IOException(ksuApp.getString(R.string.kpm_image_unreadable))

    val embedded = result.out.joinToString("\n").split(Regex("(?m)^\\[extra \\d+\\]\\s*$")).drop(1)
        .mapNotNull { section ->
            val fields = section.lineSequence().takeWhile { !it.startsWith('[') }
                .filter { '=' in it }
                .associate { it.substringBefore('=').trim() to it.substringAfter('=').trim() }
            fields["name"]?.takeIf { fields["type"].equals("KPM", ignoreCase = true) }
        }
    val mortisVersion = result.out.asSequence().map(String::trim)
        .dropWhile { it != "[additional]" }.drop(1)
        .takeWhile { !it.startsWith('[') }
        .filter { it.startsWith(MORTIS_VERSION_PREFIX) }
        .singleOrNull()?.removePrefix(MORTIS_VERSION_PREFIX)
        ?.takeIf(mortisVersionPattern::matches)
    return KpmImageInfo(result.out.any { it.trim() == "patched=true" }, embedded, mortisVersion)
}

private fun exportKpmImage(file: File, unpatch: Boolean): String {
    val resolver = ksuApp.contentResolver
    val date = SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.ROOT).format(Date())
    val fileName = if (unpatch) "MortisSU_KPM_restored_$date.img" else "MortisSU_KPM_$date.img"
    val values = ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
        put(MediaStore.MediaColumns.MIME_TYPE, "application/octet-stream")
        put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
        put(MediaStore.MediaColumns.IS_PENDING, 1)
    }
    val downloads = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
    val uri = resolver.insert(downloads, values)
        ?: throw IOException(ksuApp.getString(R.string.kpm_export_failed))

    try {
        val stream = resolver.openOutputStream(uri)
            ?: throw IOException(ksuApp.getString(R.string.kpm_export_failed))
        stream.use { output -> file.inputStream().use { input -> input.copyTo(output) } }
        values.clear()
        values.put(MediaStore.MediaColumns.IS_PENDING, 0)
        if (resolver.update(uri, values, null, null) != 1) {
            throw IOException(ksuApp.getString(R.string.kpm_export_failed))
        }
        return fileName
    } catch (e: Exception) {
        runCatching { resolver.delete(uri, null, null) }.exceptionOrNull()?.let(e::addSuppressed)
        throw e
    }
}
