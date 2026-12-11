package me.weishu.kernelsu.ui.screen.colorpalette

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Item
import com.itos.coui.layout.Scaffold
import com.itos.coui.shape.CouiShape
import com.itos.coui.slider.Slider
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiTheme
import com.itos.coui.topappbar.CouiTopAppBarDefaults
import me.weishu.kernelsu.BuildConfig
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.UiMode
import me.weishu.kernelsu.ui.component.bottombar.CompactCouiBottomBar
import me.weishu.kernelsu.ui.component.bottombar.LocalBottomBarDestinations
import me.weishu.kernelsu.ui.component.bottombar.NavigationBadgeState
import me.weishu.kernelsu.ui.component.coui.CouiLargeTopBar
import me.weishu.kernelsu.ui.component.coui.CouiPreferenceChoice
import me.weishu.kernelsu.ui.component.coui.CouiPreferenceGroup
import me.weishu.kernelsu.ui.component.coui.CouiPreferenceSwitch
import me.weishu.kernelsu.ui.theme.ColorMode
import me.weishu.kernelsu.ui.theme.CouiCardRadius
import me.weishu.kernelsu.ui.theme.defaultCouiColorScheme
import me.weishu.kernelsu.ui.theme.keyColorOptions
import kotlin.math.roundToInt

@Composable
internal fun ColorPaletteScreenCoui(state: ColorPaletteUiState, actions: ColorPaletteScreenActions) {
    val settings = state.uiState
    var radius by remember(settings.cardCornerRadius) { mutableStateOf(settings.cardCornerRadius) }
    val list = rememberLazyListState()
    val scroll = CouiTopAppBarDefaults.exitUntilCollapsedScrollBehavior {
        list.canScrollForward || list.canScrollBackward
    }
    Scaffold(
        topBar = {
            CouiLargeTopBar(
                title = stringResource(R.string.settings_theme),
                scrollBehavior = scroll,
                onBack = actions.onBack,
                backContentDescription = stringResource(R.string.settings),
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().nestedScroll(scroll.nestedScrollConnection).consumeWindowInsets(padding),
            state = list,
            contentPadding = scroll.state.contentPadding(padding, LocalDensity.current),
        ) {
            item {
                CouiThemePreview(settings.enableOfficialLauncher, settings.enableNavigationBadge, radius)
            }
            item {
                CouiPreferenceGroup {
                    val modes = UiMode.availableModes
                    CouiPreferenceChoice(
                        title = stringResource(R.string.settings_ui_mode),
                        items = themeUiModeLabels,
                        selectedIndex = modes.indexOf(state.uiMode),
                        onItemSelected = { actions.onSetUiMode(modes[it]) },
                    )
                    Divider()
                    val lightLabel = stringResource(R.string.settings_theme_mode_light)
                    val darkLabel = stringResource(R.string.settings_theme_mode_dark)
                    val appearance = listOf(ColorMode.SYSTEM, ColorMode.LIGHT, ColorMode.DARK, ColorMode.DARK_AMOLED)
                    val current = state.currentColorMode
                    CouiPreferenceChoice(
                        title = "$lightLabel / $darkLabel",
                        items = listOf(
                            stringResource(R.string.settings_theme_mode_system),
                            lightLabel,
                            darkLabel,
                            "$darkLabel (AMOLED)",
                        ),
                        selectedIndex = if (current.isAmoled) 3 else current.toNonMonetMode(),
                        onItemSelected = { actions.onSetColorMode(appearance[it]) },
                    )
                }
            }
            item {
                CouiPreferenceGroup {
                    SeedColors(settings.keyColor, actions.onSetKeyColor)
                }
            }
            item {
                CouiPreferenceGroup {
                    ThemeSlider(
                        title = stringResource(R.string.settings_card_corner_radius),
                        value = CardRadiusSlider.value(radius),
                        valueLabel = radius?.let { "$it dp" } ?: stringResource(R.string.settings_theme_mode_system),
                        range = CardRadiusSlider.range,
                        steps = CardRadiusSlider.steps,
                        onChange = { radius = CardRadiusSlider.radius(it) },
                        onFinish = { actions.onSetCardCornerRadius(radius) },
                    )
                    Divider()
                    var scale by remember(settings.pageScale) { mutableFloatStateOf(settings.pageScale) }
                    ThemeSlider(
                        title = stringResource(R.string.settings_page_scale),
                        value = scale,
                        valueLabel = "${(scale * 100).roundToInt()}%",
                        range = 0.8f..1.1f,
                        onChange = { scale = it },
                        onFinish = { actions.onSetPageScale(scale) },
                    )
                }
            }
            item {
                CouiPreferenceGroup {
                    CouiPreferenceSwitch(
                        stringResource(R.string.settings_official_icon),
                        settings.enableOfficialLauncher, actions.onSetEnableOfficialLauncher,
                    )
                    Divider()
                    CouiPreferenceSwitch(
                        stringResource(R.string.settings_navigation_badge),
                        settings.enableNavigationBadge, actions.onSetEnableNavigationBadge,
                        summary = stringResource(R.string.settings_navigation_badge_summary),
                    )
                    Divider()
                    val lines = (1..5).map { "$it ${stringResource(R.string.unit_lines)}" }
                    CouiPreferenceChoice(
                        stringResource(R.string.settings_module_description_max_lines),
                        lines, settings.moduleDescriptionMaxLines - 1,
                        onItemSelected = { actions.onSetModuleDescriptionMaxLines(it + 1) },
                        summary = stringResource(R.string.settings_module_description_max_lines_summary),
                    )
                }
            }
            item {
                CouiPreferenceGroup {
                    CouiPreferenceSwitch(stringResource(R.string.settings_scroll_animation), settings.scrollAnimation,
                        actions.onSetScrollAnimation)
                    Divider()
                    CouiPreferenceChoice(
                        title = stringResource(R.string.settings_pager_gesture_mode),
                        items = listOf(stringResource(R.string.settings_pager_gesture_native),
                            stringResource(R.string.settings_pager_gesture_cross_axis)),
                        selectedIndex = settings.pagerInterceptionMode,
                        onItemSelected = actions.onSetPagerInterceptionMode,
                        enabled = settings.scrollAnimation,
                    )
                    Divider()
                    CouiPreferenceSwitch(
                        stringResource(R.string.settings_enable_swipe_dismiss), settings.enableSwipeDismiss,
                        actions.onSetEnableSwipeDismiss, summary = stringResource(R.string.settings_enable_swipe_dismiss_summary),
                    )
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                        Divider()
                        CouiPreferenceSwitch(
                            stringResource(R.string.settings_enable_predictive_back), settings.enablePredictiveBack,
                            actions.onSetEnablePredictiveBack, summary = stringResource(R.string.settings_enable_predictive_back_summary),
                        )
                    }
                }
            }
            item { Spacer(Modifier.height(20.dp)) }
        }
    }
}

@Composable
private fun CouiThemePreview(useOfficialName: Boolean, showBadges: Boolean, radius: Int?) {
    val colors = CouiTheme.colorScheme
    val density = LocalDensity.current
    val window = LocalWindowInfo.current.containerSize
    val phoneRatio = (minOf(window.width, window.height).toFloat() / maxOf(1, window.width, window.height))
        .coerceIn(0.42f, 0.58f)
    val frame = CouiShape(20.dp)
    val card = CouiShape(radius?.dp ?: CouiCardRadius)
    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp).clearAndSetSemantics {},
        contentAlignment = Alignment.TopCenter,
    ) {
        val width = minOf(maxWidth * 0.4f, 180.dp)
        val previewScale = width / 400.dp
        if (previewScale <= 0f) return@BoxWithConstraints
        Box(
            Modifier.width(width).aspectRatio(phoneRatio).clip(frame)
                .background(colors.background).border(1.dp, colors.outlineVariant, frame),
        ) {
            CompositionLocalProvider(LocalDensity provides Density(density.density * previewScale, density.fontScale)) {
                Column(Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().weight(1f)
                            .padding(start = 16.dp, end = 16.dp, top = 40.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text(
                            text = stringResource(if (useOfficialName) R.string.app_name_official else R.string.app_name),
                            kind = CouiTextKind.HomeTitle,
                            modifier = Modifier.padding(start = 8.dp, bottom = 6.dp),
                            maxLines = 1,
                        )
                        Box(Modifier.fillMaxWidth().height(96.dp).clip(card)
                            .background(colors.accent.copy(alpha = 0.16f).compositeOver(colors.card)))
                        Column(Modifier.fillMaxWidth().weight(1f).clip(card).background(colors.card)) {
                            PreviewInfoRow(stringResource(R.string.home_manager_version), BuildConfig.VERSION_NAME)
                            Divider()
                            PreviewInfoRow(stringResource(R.string.home_device_model), Build.MODEL)
                        }
                    }
                    CompactCouiBottomBar(
                        destinations = LocalBottomBarDestinations.current, selected = 0,
                        navigationBadge = if (showBadges) NavigationBadgeState(moduleUpdatableCount = 1) else NavigationBadgeState(),
                        onSelect = null, insets = WindowInsets(0, 0, 0, 0),
                    )
                }
            }
        }
    }
}

@Composable
private fun PreviewInfoRow(label: String, value: String) {
    Item(trailing = {
        Text(text = value, kind = CouiTextKind.ItemValue, color = CouiTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.widthIn(max = 160.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }) { Text(text = label, kind = CouiTextKind.ItemTitle, maxLines = 1, overflow = TextOverflow.Ellipsis) }
}

@Composable
private fun SeedColors(selected: Int, onSelect: (Int) -> Unit) {
    val seeds = remember { listOf(0) + keyColorOptions }
    val selectedIndex = seeds.indexOf(selected).coerceAtLeast(0)
    val currentName = stringResource(themeColorNames[selectedIndex])
    Item(trailing = {
        Text(text = currentName, kind = CouiTextKind.ItemValue, color = CouiTheme.colorScheme.onSurfaceVariant)
    }) {
        Text(text = stringResource(R.string.settings_key_color), kind = CouiTextKind.ItemTitle)
    }
    LazyRow(
        modifier = Modifier.fillMaxWidth().selectableGroup().padding(bottom = 10.dp),
        contentPadding = PaddingValues(horizontal = 10.dp),
        state = rememberLazyListState(initialFirstVisibleItemIndex = selectedIndex),
    ) {
        itemsIndexed(seeds, key = { _, seed -> seed }) { index, seed ->
            val label = stringResource(themeColorNames[index])
            val colors = CouiTheme.colorScheme
            val isSelected = selected == seed
            Box(
                modifier = Modifier.size(48.dp).clip(CircleShape)
                    .selectable(selected = isSelected, role = Role.RadioButton, onClick = { onSelect(seed) })
                    .semantics { contentDescription = label },
                contentAlignment = Alignment.Center,
            ) {
                val outline = if (isSelected) Modifier.border(2.dp, colors.accentOnSurface, CircleShape) else Modifier
                val swatch = if (seed == 0) defaultCouiColorScheme(CouiTheme.isDark).accent else Color(seed)
                Box(Modifier.size(36.dp).then(outline).padding(4.dp).background(swatch, CircleShape))
            }
        }
    }
}

@Composable
private fun ThemeSlider(
    title: String,
    value: Float,
    valueLabel: String,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
    onFinish: () -> Unit,
    steps: Int = 0,
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(text = title, kind = CouiTextKind.ItemTitle, modifier = Modifier.weight(1f))
            Text(text = valueLabel, kind = CouiTextKind.ItemValue, color = CouiTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End)
        }
        Slider(modifier = Modifier.fillMaxWidth().semantics {
            contentDescription = title
            stateDescription = valueLabel
        },
            value = value, valueRange = range, steps = steps, onValueChange = onChange, onValueChangeFinished = onFinish)
    }
}
