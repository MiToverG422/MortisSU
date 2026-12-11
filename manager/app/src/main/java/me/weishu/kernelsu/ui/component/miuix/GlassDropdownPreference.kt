package me.weishu.kernelsu.ui.component.miuix

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import me.weishu.kernelsu.ui.theme.LocalCardCornerRadius
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.DropdownArrowEndAction
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassDropdownPopup
import top.yukonga.miuix.kmp.glass.GlassPopupAnchor
import top.yukonga.miuix.kmp.glass.GlassPopupItem
import top.yukonga.miuix.kmp.glass.GlassPopupSizing
import top.yukonga.miuix.kmp.glass.GlassTransformPopup
import top.yukonga.miuix.kmp.glass.glassPopupAnchor
import top.yukonga.miuix.kmp.glass.glassPopupAnchorValue
import top.yukonga.miuix.kmp.glass.rememberGlassPopupAnchor
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
internal fun GlassDropdownPreference(
    title: String,
    items: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    backdrop: Backdrop?,
    summary: String? = null,
    startAction: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    sizing: GlassPopupSizing = GlassPopupSizing(),
) {
    val menu = rememberGlassMenuState()
    val anchor = rememberGlassPopupAnchor()
    var bounds by remember { mutableStateOf(Rect.Zero) }
    val available = enabled && items.isNotEmpty()
    val haptics = LocalHapticFeedback.current
    val radius = LocalCardCornerRadius.current
    val color = if (available) MiuixTheme.colorScheme.onSurfaceVariantActions else MiuixTheme.colorScheme.disabledOnSecondaryVariant
    LaunchedEffect(available) {
        if (!available) menu.dismiss()
    }

    BasicComponent(
        title = title,
        summary = summary,
        startAction = startAction,
        endActions = {
            Row(
                modifier = Modifier.cardDropdownAnchor(anchor, radius)
                    .onGloballyPositioned { bounds = it.boundsInWindow() },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.getOrNull(selectedIndex)?.let { value ->
                    Text(
                        text = value,
                        modifier = Modifier.padding(end = 8.dp).weight(1f, fill = false),
                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                        color = color,
                        textAlign = TextAlign.End,
                    )
                }
                DropdownArrowEndAction(actionColor = color)
            }
        },
        role = Role.DropdownList,
        holdDownState = menu.isOpen,
        enabled = available,
        onClick = {
            menu.open()
            haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
        },
    )
    GlassMenuLayer(menu) {
        CardDropdownPopup(
            show = menu.isOpen && available,
            onDismissRequest = menu::dismiss,
            backdrop = backdrop,
            anchor = anchor,
            anchorBounds = bounds,
            radius = radius,
            sizing = sizing,
        ) {
            items.forEachIndexed { index, value ->
                GlassPopupItem(text = value, selected = index == selectedIndex, onClick = {
                    menu.dismiss()
                    haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                    onSelectedIndexChange(index)
                })
            }
        }
    }
}

internal fun Modifier.cardDropdownAnchor(anchor: GlassPopupAnchor, radius: Dp?): Modifier =
    if (radius == null) glassPopupAnchorValue(anchor) else glassPopupAnchor(anchor, radius)

@Composable
internal fun BoxScope.CardDropdownPopup(
    show: Boolean,
    onDismissRequest: () -> Unit,
    backdrop: Backdrop?,
    anchor: GlassPopupAnchor,
    anchorBounds: Rect,
    radius: Dp?,
    sizing: GlassPopupSizing = GlassPopupSizing(),
    content: @Composable ColumnScope.() -> Unit,
) {
    if (radius == null) {
        GlassDropdownPopup(
            show = show,
            onDismissRequest = onDismissRequest,
            anchorBounds = anchorBounds,
            backdrop = backdrop,
            anchor = anchor,
            sizing = sizing,
            content = content,
        )
    } else {
        // The stock dropdown starts at 4.dp. Its spring can overshoot a square end shape into a
        // negative corner. Matching both ends of the native transform keeps every frame valid.
        GlassTransformPopup(
            show = show,
            onDismissRequest = onDismissRequest,
            anchor = anchor,
            backdrop = backdrop,
            anchorContent = {},
            simplified = true,
            cornerRadius = radius,
            sizing = sizing,
            content = content,
        )
    }
}
