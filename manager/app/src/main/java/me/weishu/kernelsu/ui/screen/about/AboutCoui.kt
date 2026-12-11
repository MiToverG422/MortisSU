package me.weishu.kernelsu.ui.screen.about

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.FixedScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.itos.coui.layout.Divider
import com.itos.coui.shape.CouiShape
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiTheme
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.coui.CouiPreferenceGroup
import me.weishu.kernelsu.ui.component.coui.CouiPreferenceLink
import me.weishu.kernelsu.ui.component.coui.CouiPreferencePage

@Composable
internal fun AboutScreenCoui(state: AboutUiState, actions: AboutScreenActions) {
    CouiPreferencePage(state.title, onBack = actions.onBack, backContentDescription = stringResource(R.string.settings)) {
        CouiPreferenceGroup {
            Row(
                modifier = Modifier.padding(20.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.size(64.dp).clip(CouiShape(16.dp)).background(Color.White),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(state.appIconRes),
                        contentDescription = null,
                        contentScale = if (state.appIconRes == R.drawable.ic_mortissu_art) ContentScale.Fit else FixedScale(1f),
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = state.appName, kind = CouiTextKind.TopBar)
                    Text(text = state.versionName, kind = CouiTextKind.ItemSummary, color = CouiTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        if (state.links.isNotEmpty()) {
            CouiPreferenceGroup {
                state.links.forEachIndexed { index, link ->
                    if (index > 0) Divider()
                    CouiPreferenceLink(title = link.fullText) { actions.onOpenLink(link.url) }
                }
            }
        }
    }
}
