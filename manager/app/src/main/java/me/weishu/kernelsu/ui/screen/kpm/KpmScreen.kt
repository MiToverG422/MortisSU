package me.weishu.kernelsu.ui.screen.kpm

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlinx.coroutines.launch
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.LocalUiMode
import me.weishu.kernelsu.ui.UiMode
import me.weishu.kernelsu.ui.component.dialog.rememberConfirmDialog
import me.weishu.kernelsu.ui.util.KpmAction
import me.weishu.kernelsu.ui.util.KpmInventory
import me.weishu.kernelsu.ui.util.KpmModule
import me.weishu.kernelsu.ui.util.KpmStatus
import me.weishu.kernelsu.ui.util.changeKpmPlugin
import me.weishu.kernelsu.ui.util.getKpmInventory
import me.weishu.kernelsu.ui.util.importKpmPlugin
import me.weishu.kernelsu.ui.util.inspectKpmPlugin
import top.yukonga.miuix.kmp.basic.SnackbarHostState as MiuixSnackbarHostState

@Composable
internal fun KpmPager(bottomInnerPadding: Dp, isCurrentPage: Boolean) {
    val scope = rememberCoroutineScope()
    val resources = LocalResources.current
    val uiMode = LocalUiMode.current
    val materialSnackbar = remember { SnackbarHostState() }
    val miuixSnackbar = remember { MiuixSnackbarHostState() }
    var inventory by remember { mutableStateOf<KpmInventory?>(null) }
    var refreshRequest by remember { mutableIntStateOf(0) }
    var expandedPlugin by rememberSaveable { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var refreshing by remember { mutableStateOf(false) }
    var pendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    LifecycleResumeEffect(isCurrentPage, refreshRequest) {
        val job = if (isCurrentPage) {
            refreshing = true
            scope.launch {
                inventory = getKpmInventory()
                refreshing = false
            }
        } else {
            null
        }
        onPauseOrDispose {
            job?.cancel()
            refreshing = false
        }
    }

    suspend fun showError(error: Int) {
        val message = resources.getString(error)
        when (uiMode) {
            UiMode.Material, UiMode.Coui -> materialSnackbar.showSnackbar(message)
            UiMode.Miuix -> miuixSnackbar.showSnackbar(message)
        }
    }

    fun updatePlugins(action: suspend () -> Int?) {
        if (busy) return
        busy = true
        scope.launch {
            try {
                val error = action()
                refreshRequest += 1
                if (error != null) scope.launch { showError(error) }
            } finally {
                busy = false
            }
        }
    }

    val confirmation = rememberConfirmDialog(
        onConfirm = {
            pendingAction?.invoke()
            pendingAction = null
        },
        onDismiss = { pendingAction = null },
    )
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null && !busy) {
            busy = true
            scope.launch {
                val module = try {
                    inspectKpmPlugin(uri)
                } finally {
                    busy = false
                }
                if (module == null) {
                    showError(R.string.kpm_plugin_invalid)
                } else {
                    pendingAction = {
                        updatePlugins {
                            val error = importKpmPlugin(uri, module.name)
                            if (error == null) expandedPlugin = module.name
                            error
                        }
                    }
                    val details = listOfNotNull(module.name, module.version, module.author, module.description)
                    confirmation.showConfirm(resources.getString(R.string.kpm_plugin_import), details.joinToString("\n"))
                }
            }
        }
    }
    val actions = KpmScreenActions(
        refresh = { if (!refreshing && !busy) refreshRequest += 1 },
        importPlugin = { if (!busy) launcher.launch(arrayOf("*/*")) },
        expand = { name -> expandedPlugin = name.takeIf { it != expandedPlugin } },
        change = { module, action ->
            if (action == KpmAction.Remove) {
                pendingAction = { updatePlugins { changeKpmPlugin(module, action) } }
                confirmation.showConfirm(
                    resources.getString(R.string.kpm_plugin_remove),
                    resources.getString(R.string.kpm_plugin_remove_message, module.name),
                )
            } else {
                updatePlugins { changeKpmPlugin(module, action) }
            }
        },
    )
    val state = KpmScreenState(inventory, expandedPlugin, busy, refreshing)
    when (uiMode) {
        UiMode.Material -> KpmMaterial(state, actions, bottomInnerPadding, materialSnackbar)
        UiMode.Coui -> KpmCoui(state, actions, bottomInnerPadding, materialSnackbar)
        UiMode.Miuix -> KpmMiuix(state, actions, bottomInnerPadding, miuixSnackbar)
    }
}

internal data class KpmScreenState(
    val inventory: KpmInventory?,
    val expandedPlugin: String?,
    val busy: Boolean,
    val refreshing: Boolean,
) {
    val modules: List<KpmModule> get() = inventory?.modules.orEmpty()
    val canImport: Boolean get() = inventory?.backend?.canManagePlugins == true
    val listFailed: Boolean get() = inventory?.listFailed == true

    fun canToggleRuntime(module: KpmModule): Boolean =
        !busy && !refreshing && inventory?.backend?.status == KpmStatus.Active &&
            !listFailed && (module.loaded || module.installed)

    fun search(query: String): List<KpmModule> {
        val term = query.trim()
        if (term.isEmpty()) return modules
        return modules.filter { module ->
            module.name.contains(term, ignoreCase = true) ||
                module.author?.contains(term, ignoreCase = true) == true ||
                module.description?.contains(term, ignoreCase = true) == true
        }
    }
}

internal data class KpmScreenActions(
    val refresh: () -> Unit,
    val importPlugin: () -> Unit,
    val expand: (String) -> Unit,
    val change: (KpmModule, KpmAction) -> Unit,
)

@Composable
internal fun kpmPluginDescription(module: KpmModule): String {
    val license = module.license?.let { stringResource(R.string.kpm_plugin_license, it) }
    return listOfNotNull(module.description, license).joinToString("\n")
}
