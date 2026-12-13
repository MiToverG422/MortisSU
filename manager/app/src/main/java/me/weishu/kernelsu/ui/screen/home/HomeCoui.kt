package me.weishu.kernelsu.ui.screen.home

import me.weishu.kernelsu.ui.uiFlag
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Warning
import me.weishu.kernelsu.ui.component.coui.CouiIcon
import me.weishu.kernelsu.ui.component.coui.CouiLargeTopBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.itos.coui.button.Button
import com.itos.coui.button.CouiButtonStyle
import com.itos.coui.motion.couiPressMotion
import com.itos.coui.motion.rememberCouiPressMotion
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Item
import com.itos.coui.layout.Scaffold
import com.itos.coui.shape.CouiShape
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiTheme
import com.itos.coui.theme.CouiColor
import com.itos.coui.topappbar.CouiTopAppBarDefaults
import me.weishu.kernelsu.Natives
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.WarningLevel
import me.weishu.kernelsu.ui.component.rebootlistpopup.RebootListPopup
import me.weishu.kernelsu.ui.theme.CouiCardRadius
import me.weishu.kernelsu.ui.theme.LocalCardCornerRadius

@Composable
internal fun HomePagerCoui(
    state: HomeUiState,
    actions: HomeActions,
    corePatchVersion: String?,
    zygiskVersion: String,
    metamoduleVersion: String,
    bottomInnerPadding: Dp,
) {
    val scrollState = rememberScrollState()
    val scrollBehavior = CouiTopAppBarDefaults.exitUntilCollapsedScrollBehavior { scrollState.maxValue > 0 }
    val density = LocalDensity.current
    val information = homeInformation(
        state.systemInfo, corePatchVersion, zygiskVersion, metamoduleVersion, actions.onCorePatchInstallClick,
    )
    Scaffold(
        windowInsets = if (Natives.isFullFeatured()) {
            WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
        } else {
            WindowInsets.safeDrawing
        },
        topBar = {
            CouiLargeTopBar(
                title = state.appName,
                actions = { RebootListPopup() },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .verticalScroll(scrollState)
                .padding(scrollBehavior.state.contentPadding(innerPadding, density))
                .consumeWindowInsets(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            HomeNotices(state, actions) { message, level, onClick ->
                val scheme = CouiTheme.colorScheme
                val warningColor = if (level == WarningLevel.Error) {
                    if (CouiTheme.isDark) CouiColor.Night.RED else CouiColor.Day.RED
                } else {
                    if (CouiTheme.isDark) CouiColor.Night.ORANGE else CouiColor.Day.ORANGE
                }
                HomeCard(color = warningColor.copy(alpha = 0.14f).compositeOver(scheme.card)) {
                    Item(onClick = onClick) {
                        Text(
                            text = message,
                            kind = CouiTextKind.ItemTitle,
                            color = scheme.onSurface,
                        )
                    }
                }
            }
            StatusCard(state, actions)
            InformationGroup(information.system)
            if (information.security.isNotEmpty()) InformationGroup(information.security)
            SupportLinks(actions.onOpenUrl)
            Spacer(Modifier.height(bottomInnerPadding))
        }
    }
}

@Composable
private fun StatusCard(state: HomeUiState, actions: HomeActions) {
    val active = state.ksuVersion != null
    val canInstall = !active && state.kernelVersion.isGKI()
    val canJailbreak = canInstall && state.isSELinuxPermissive
    val colors = CouiTheme.colorScheme
    val statusColor = if (active) colors.accentOnSurface else if (CouiTheme.isDark) CouiColor.Night.RED else CouiColor.Day.RED
    val icon = when {
        active -> Icons.Rounded.CheckCircle
        canInstall -> Icons.Rounded.Warning
        else -> Icons.Rounded.Block
    }
    val title = when {
        active -> stringResource(R.string.home_working)
        canInstall -> stringResource(R.string.home_not_installed)
        else -> stringResource(R.string.home_unsupported)
    }
    val summary = when {
        active -> stringResource(R.string.home_working_version, "${state.ksuVersion}-${state.kernelUAPIVersion}")
        canInstall -> stringResource(R.string.home_click_to_install)
        else -> stringResource(R.string.home_unsupported_reason)
    }
    HomeCard {
        Item(
            icon = { CouiIcon(icon, description = null, tint = statusColor) },
            onClick = actions.onInstallClick.takeUnless { state.isLateLoadMode },
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            summary = {
                Text(text = summary, kind = CouiTextKind.ItemSummary, color = colors.onSurfaceVariant)
                if (active && state.isSafeMode) {
                    Text(text = stringResource(R.string.safe_mode), kind = CouiTextKind.ItemSummary)
                }
                if (active && state.isLateLoadMode) {
                    Text(text = stringResource(R.string.jailbreak_mode), kind = CouiTextKind.ItemSummary)
                }
                if (state.showCustomLkmBadge) {
                    Text(text = stringResource(R.string.home_lkm_custom), kind = CouiTextKind.ItemSummary)
                }
            },
            trailing = {
                if (active) {
                    val mode = when (state.lkmMode) {
                        null -> if (Build.SUPPORTED_64_BIT_ABIS.isEmpty()) "32-BIT" else "LEGACY"
                        true -> "LKM"
                        false -> "GKI"
                    }
                    Text(
                        text = mode,
                        kind = CouiTextKind.ItemValue,
                        color = colors.accentOnSurface,
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .background(colors.accentOnSurface.copy(alpha = 0.10f), CouiShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            },
        ) {
            Text(text = title, kind = CouiTextKind.ItemTitle)
        }
        if (canJailbreak) {
            Button(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                text = stringResource(R.string.home_jailbreak),
                onClick = actions.onJailbreakClick,
                style = CouiButtonStyle.Primary,
            )
        }
    }
}

@Composable
private fun InformationGroup(rows: List<HomeInfoItem>) {
    HomeCard {
        rows.forEachIndexed { index, row ->
            if (index != 0) Divider()
            val feedback = if (row.onClick == null) {
                val press = rememberCouiPressMotion()
                Modifier.couiPressMotion(press, cancelOnConsumedMove = true).graphicsLayer {
                    scaleX = press.scale.value
                    scaleY = press.scale.value
                }
            } else Modifier
            Item(modifier = feedback, onClick = row.onClick) {
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val labelWidth = maxWidth * 0.38f
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            modifier = Modifier.widthIn(max = labelWidth),
                            text = row.label,
                            kind = CouiTextKind.ItemTitle,
                            color = CouiTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            modifier = Modifier.weight(1f),
                            text = row.value,
                            kind = CouiTextKind.ItemTitle,
                            textAlign = TextAlign.End,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SupportLinks(onOpenUrl: (String) -> Unit) {
    val support = !uiFlag("hide_support")
    val learn = !uiFlag("hide_learn")
    if (!support && !learn) return
    val learnMoreUrl = stringResource(R.string.home_learn_kernelsu_url)
    HomeCard {
        if (support) SupportLink(
            title = stringResource(R.string.home_support_title),
            summary = stringResource(R.string.home_support_content),
            icon = Icons.Filled.VolunteerActivism,
            onClick = { onOpenUrl("https://patreon.com/weishu") },
        )
        if (support && learn) Divider()
        if (learn) SupportLink(
            title = stringResource(R.string.home_learn_kernelsu),
            summary = stringResource(R.string.home_click_to_learn_kernelsu),
            icon = Icons.AutoMirrored.Filled.MenuBook,
            onClick = { onOpenUrl(learnMoreUrl) },
        )
    }
}

@Composable
private fun SupportLink(title: String, summary: String, icon: ImageVector, onClick: () -> Unit) {
    val colors = CouiTheme.colorScheme
    Item(
        onClick = onClick,
        icon = { CouiIcon(icon, description = null, tint = colors.accentOnSurface) },
        summary = { Text(text = summary, kind = CouiTextKind.ItemSummary, color = colors.onSurfaceVariant) },
        trailing = {
            CouiIcon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                description = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        },
    ) {
        Text(text = title, kind = CouiTextKind.ItemTitle)
    }
}

@Composable
private fun HomeCard(
    color: Color = CouiTheme.colorScheme.card,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CouiShape(LocalCardCornerRadius.current ?: CouiCardRadius, 3f))
            .background(color),
        content = content,
    )
}
