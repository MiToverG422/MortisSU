package me.weishu.kernelsu.ui.util

import android.net.Uri
import com.topjohnwu.superuser.Shell
import com.topjohnwu.superuser.ShellUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ksuApp
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import kotlin.io.path.createTempDirectory

private const val KPM_DIR = "/data/adb/mortissu/kpm"
private const val PLUGINS = "$KPM_DIR/plugins"
private const val AUTOLOAD = "$KPM_DIR/autoload"
private const val BOOT_SCRIPT = "/data/adb/service.d/mortissu-kpm.sh"
private val pluginChanges = Mutex()

internal data class KpmModule(
    val name: String,
    val version: String? = null,
    val author: String? = null,
    val description: String? = null,
    val license: String? = null,
    val loaded: Boolean = false,
    val installed: Boolean = false,
    val loadOnBoot: Boolean = false,
)

internal data class KpmInventory(
    val backend: KpmBackend,
    val modules: List<KpmModule>,
    val listFailed: Boolean = false,
)

internal enum class KpmAction {
    Load, Unload, Remove, EnableAtBoot, DisableAtBoot
}

internal suspend fun getKpmInventory(): KpmInventory = withContext(Dispatchers.IO) {
    val shell = getRootShell()
    val backend = shell.probeKpmBackend()
    if (!backend.canManagePlugins) return@withContext KpmInventory(backend, emptyList())

    val modules = mutableMapOf<String, KpmModule>()
    val installed = shell.kpmQuery(
        """for file in $PLUGINS/*.kpm; do
            |  if [ -f "${'$'}file" ]; then printf '%s\n' "${'$'}file"; fi
            |done""".trimMargin()
    )
    for (path in installed.out.filter { it.startsWith("$PLUGINS/") && it.endsWith(".kpm") }) {
        val info = shell.kpmQuery("${kptools.path.shellQuote()} -l -M ${path.shellQuote()}")
        val module = parseKpmPlugin(info.out) ?: continue
        if (path != pluginPath(module.name)) continue
        modules[module.name] = module.copy(
            installed = true,
            loadOnBoot = ShellUtils.fastCmdResult(shell, "test -f ${startupMarker(module.name).shellQuote()}"),
        )
    }

    val client = kpatchClient.path.shellQuote()
    val loaded = if (backend.status == KpmStatus.Active) shell.kpmQuery("$client kpm list") else null
    if (loaded?.isSuccess == true) {
        for (name in loaded.out.map(String::trim).filter(String::isNotEmpty).distinct()) {
            val info = shell.kpmQuery("$client kpm info ${name.shellQuote()}")
            val live = parseKpmPlugin(info.out) ?: KpmModule(name)
            val saved = modules[name]
            modules[name] = live.copy(
                name = name,
                loaded = true,
                installed = saved?.installed == true,
                loadOnBoot = saved?.loadOnBoot == true,
                version = live.version ?: saved?.version,
                author = live.author ?: saved?.author,
                description = live.description ?: saved?.description,
                license = live.license ?: saved?.license,
            )
        }
    }
    KpmInventory(backend, modules.values.sortedBy { it.name.lowercase() }, !installed.isSuccess || loaded?.isSuccess == false)
}

internal suspend fun inspectKpmPlugin(uri: Uri): KpmModule? = withContext(Dispatchers.IO) {
    try {
        withPluginFile(uri, ::readPlugin)
    } catch (_: IOException) {
        null
    } catch (_: SecurityException) {
        null
    }
}

internal suspend fun importKpmPlugin(uri: Uri, expectedName: String): Int? = withContext(Dispatchers.IO) {
    pluginChanges.withLock {
        val shell = getRootShell()
        val backend = shell.probeKpmBackend()
        if (!backend.canManagePlugins) return@withLock R.string.kpm_plugin_action_failed
        val destination = pluginPath(expectedName).shellQuote()
        val loaded = if (backend.status == KpmStatus.Active) {
            shell.kpmQuery("${kpatchClient.path.shellQuote()} kpm list")
        } else {
            null
        }
        if (loaded?.isSuccess == false) return@withLock R.string.kpm_plugin_action_failed
        if (expectedName in loaded?.out.orEmpty().map(String::trim) ||
            ShellUtils.fastCmdResult(shell, "test -e $destination")
        ) {
            return@withLock R.string.kpm_plugin_exists
        }
        try {
            withPluginFile(uri) { input ->
                if (readPlugin(input)?.name != expectedName) return@withPluginFile R.string.kpm_plugin_invalid
                val temp = "$PLUGINS/.${input.parentFile?.name}.tmp".shellQuote()
                val result = shell.kpmQuery(
                    "mkdir -p $PLUGINS && cp ${input.path.shellQuote()} $temp && chmod 0600 $temp && mv $temp $destination"
                )
                if (result.isSuccess) {
                    null
                } else {
                    shell.kpmQuery("rm -f $temp")
                    R.string.kpm_plugin_action_failed
                }
            }
        } catch (_: IOException) {
            R.string.kpm_plugin_invalid
        } catch (_: SecurityException) {
            R.string.kpm_plugin_invalid
        }
    }
}

internal suspend fun changeKpmPlugin(module: KpmModule, action: KpmAction): Int? = withContext(Dispatchers.IO) {
    pluginChanges.withLock {
        val shell = getRootShell()
        val backend = shell.probeKpmBackend()
        if (!backend.canManagePlugins) return@withLock R.string.kpm_plugin_action_failed
        val active = backend.status == KpmStatus.Active
        val client = kpatchClient.path.shellQuote()
        val plugin = pluginPath(module.name).shellQuote()
        val marker = startupMarker(module.name).shellQuote()
        val name = module.name.shellQuote()
        val completed = when (action) {
            KpmAction.Load -> active && ShellUtils.fastCmdResult(shell, "test -f $plugin && $client kpm load $plugin")
            KpmAction.Unload -> active && ShellUtils.fastCmdResult(shell, "$client kpm unload $name")
            KpmAction.Remove -> {
                val loaded = if (active) shell.kpmQuery("$client kpm list") else null
                val canRemove = loaded == null || loaded.isSuccess &&
                    (module.name !in loaded.out.map(String::trim) || ShellUtils.fastCmdResult(shell, "$client kpm unload $name"))
                canRemove && ShellUtils.fastCmdResult(shell, "rm -f $marker $plugin")
            }
            KpmAction.EnableAtBoot -> shell.enableKpmAutoload(plugin, marker)
            KpmAction.DisableAtBoot -> ShellUtils.fastCmdResult(shell, "rm -f $marker")
        }
        if (completed) null else R.string.kpm_plugin_action_failed
    }
}

private fun Shell.enableKpmAutoload(plugin: String, marker: String): Boolean {
    val script = createTempDirectory(ksuApp.cacheDir.toPath(), "kpm-startup-").toFile()
    return try {
        val source = File(script, "startup.sh")
        ksuApp.assets.open("kpm-startup.sh").use { input -> source.outputStream().use { input.copyTo(it) } }
        ShellUtils.fastCmdResult(
            this,
            """test -f $plugin &&
                |mkdir -p $AUTOLOAD /data/adb/service.d &&
                |cp ${kpatchClient.path.shellQuote()} $KPM_DIR/kpatch.tmp &&
                |chmod 0700 $KPM_DIR/kpatch.tmp &&
                |mv $KPM_DIR/kpatch.tmp $KPM_DIR/kpatch &&
                |cp ${source.path.shellQuote()} $BOOT_SCRIPT.tmp &&
                |chmod 0700 $BOOT_SCRIPT.tmp &&
                |mv $BOOT_SCRIPT.tmp $BOOT_SCRIPT &&
                |touch $marker""".trimMargin()
        )
    } catch (_: IOException) {
        false
    } finally {
        script.deleteRecursively()
    }
}

private fun <T> withPluginFile(uri: Uri, action: (File) -> T): T {
    val work = createTempDirectory(ksuApp.cacheDir.toPath(), "kpm-plugin-").toFile()
    return try {
        val file = File(work, "plugin.kpm")
        val source = ksuApp.contentResolver.openInputStream(uri) ?: throw IOException("Cannot read plugin")
        source.use { input -> file.outputStream().use { input.copyTo(it) } }
        action(file)
    } finally {
        work.deleteRecursively()
    }
}

private fun readPlugin(file: File): KpmModule? = Shell.Builder.create().build("/system/bin/sh").use { shell ->
    val info = shell.kpmQuery("${kptools.path.shellQuote()} -l -M ${file.path.shellQuote()}")
    if (info.isSuccess) parseKpmPlugin(info.out) else null
}

private fun parseKpmPlugin(lines: List<String>): KpmModule? {
    val fields = lines.filter { '=' in it }.associate { it.substringBefore('=').trim() to it.substringAfter('=').trim() }
    val name = fields["name"]?.takeIf { it.isNotBlank() && it.none(Char::isISOControl) } ?: return null
    return KpmModule(
        name,
        version = fields["version"]?.takeIf(String::isNotBlank),
        author = fields["author"]?.takeIf(String::isNotBlank),
        description = fields["description"]?.takeIf(String::isNotBlank),
        license = fields["license"]?.takeIf(String::isNotBlank),
    )
}

private fun pluginId(name: String): String =
    MessageDigest.getInstance("SHA-256").digest(name.toByteArray()).toHexString()

private fun pluginPath(name: String): String = "$PLUGINS/${pluginId(name)}.kpm"
private fun startupMarker(name: String): String = "$AUTOLOAD/${pluginId(name)}"
