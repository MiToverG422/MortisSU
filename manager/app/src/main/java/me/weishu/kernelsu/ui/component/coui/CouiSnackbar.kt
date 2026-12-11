package me.weishu.kernelsu.ui.component.coui

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.dismiss
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.itos.coui.button.Button
import com.itos.coui.shape.CouiShape
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiTheme
import kotlinx.coroutines.delay

@Composable
internal fun CouiSnackbar(host: SnackbarHostState, modifier: Modifier = Modifier) {
    val current = host.currentSnackbarData
    val accessibility = LocalAccessibilityManager.current
    LaunchedEffect(current, accessibility) {
        val data = current ?: return@LaunchedEffect
        val duration = when (data.visuals.duration) {
            SnackbarDuration.Short -> 4_000L
            SnackbarDuration.Long -> 10_000L
            SnackbarDuration.Indefinite -> return@LaunchedEffect
        }
        delay(accessibility?.calculateRecommendedTimeoutMillis(duration, containsText = true,
            containsControls = data.visuals.actionLabel != null || data.visuals.withDismissAction) ?: duration)
        data.dismiss()
    }
    AnimatedContent(current, modifier = modifier, label = "Snackbar") { data ->
        if (data != null) {
            Row(
                Modifier.fillMaxWidth().background(CouiTheme.colorScheme.card, CouiShape(16.dp)).semantics {
                    liveRegion = LiveRegionMode.Polite
                    dismiss { data.dismiss(); true }
                }.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(Modifier.weight(1f), data.visuals.message, CouiTextKind.ItemSummary)
                data.visuals.actionLabel?.let { Button(text = it, onClick = data::performAction) }
                if (data.visuals.withDismissAction) {
                    Button(text = androidx.compose.ui.res.stringResource(android.R.string.cancel), onClick = data::dismiss)
                }
            }
        }
    }
}
