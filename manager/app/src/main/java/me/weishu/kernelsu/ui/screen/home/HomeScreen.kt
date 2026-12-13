package me.weishu.kernelsu.ui.screen.home

import android.content.Intent
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.weishu.kernelsu.R
import me.weishu.kernelsu.magica.MagicaService
import me.weishu.kernelsu.ui.LocalUiMode
import me.weishu.kernelsu.ui.UiMode
import me.weishu.kernelsu.ui.component.dialog.rememberLoadingDialog
import me.weishu.kernelsu.ui.navigation3.Navigator
import me.weishu.kernelsu.ui.navigation3.Route
import me.weishu.kernelsu.ui.util.KPM_UI_ENABLED
import me.weishu.kernelsu.ui.util.KpmStatus
import me.weishu.kernelsu.ui.viewmodel.HomeViewModel
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun HomePager(
    navigator: Navigator,
    bottomInnerPadding: Dp,
    viewModel: HomeViewModel,
    isCurrentPage: Boolean = true,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val componentVersions by viewModel.componentVersions.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current
    val loadingDialog = rememberLoadingDialog()
    val scope = rememberCoroutineScope()
    if (isCurrentPage) {
        LifecycleResumeEffect(viewModel) {
            viewModel.refresh()
            onPauseOrDispose { }
        }
    }

    val versions = componentVersions
    val corePatch = versions?.corePatch?.takeIf { it.status == KpmStatus.Active }
    val corePatchVersion = if (KPM_UI_ENABLED) {
        versions?.let { corePatch?.version ?: stringResource(R.string.kpm_version_unpatched) }.orEmpty()
    } else null
    val moduleNotDetected = stringResource(R.string.home_module_not_detected)
    val zygiskVersion = versions?.let { it.zygisk ?: moduleNotDetected }.orEmpty()
    val metamoduleVersion = versions?.let { it.mountImplementation ?: moduleNotDetected }.orEmpty()
    val openCorePatchInstall: () -> Unit = { navigator.push(Route.Install(openKpm = true)) }
    val actions = HomeActions(
        onInstallClick = { navigator.push(Route.Install()) },
        onOpenUrl = uriHandler::openUri,
        onCorePatchInstallClick = openCorePatchInstall.takeIf {
            KPM_UI_ENABLED && corePatch?.canPatch == true && !uiState.isLateLoadMode
        },
        onJailbreakClick = {
            loadingDialog.showLoading()
            context.startService(Intent(context, MagicaService::class.java))
            // Manager will be force-stopped and restarted by late-load on success.
            // If that doesn't happen within timeout, jailbreak likely failed.
            scope.launch(Dispatchers.IO) {
                delay(30_000.milliseconds)
                withContext(Dispatchers.Main) {
                    loadingDialog.hide()
                    Toast.makeText(context, R.string.jailbreak_timeout, Toast.LENGTH_LONG).show()
                }
            }
        },
    )

    when (LocalUiMode.current) {
        UiMode.Miuix -> HomePagerMiuix(
            state = uiState,
            actions = actions,
            corePatchVersion = corePatchVersion,
            zygiskVersion = zygiskVersion,
            metamoduleVersion = metamoduleVersion,
            bottomInnerPadding = bottomInnerPadding,
        )

        UiMode.Material -> HomePagerMaterial(
            state = uiState,
            actions = actions,
            corePatchVersion = corePatchVersion,
            zygiskVersion = zygiskVersion,
            metamoduleVersion = metamoduleVersion,
            bottomInnerPadding = bottomInnerPadding,
        )

        UiMode.Coui -> HomePagerCoui(
            state = uiState,
            actions = actions,
            corePatchVersion = corePatchVersion,
            zygiskVersion = zygiskVersion,
            metamoduleVersion = metamoduleVersion,
            bottomInnerPadding = bottomInnerPadding,
        )
    }
}
