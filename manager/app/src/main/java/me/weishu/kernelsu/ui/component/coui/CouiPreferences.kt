package me.weishu.kernelsu.ui.component.coui

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.rounded.UnfoldMore
import com.itos.coui.menu.couiMenuAnchor
import com.itos.coui.menu.rememberCouiMenuAnchor
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.itos.coui.menu.Menu
import com.itos.coui.menu.CouiMenuItem
import com.itos.coui.effect.couiButtonFeedback
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Item
import com.itos.coui.shape.CouiShape
import com.itos.coui.switch.Switch
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiTheme
import me.weishu.kernelsu.ui.theme.CouiCardRadius
import me.weishu.kernelsu.ui.theme.LocalCardCornerRadius

@Composable
internal fun CouiPreferenceGroup(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier.fillMaxWidth()
            .padding(horizontal = CouiPageDefaults.horizontalMargin)
            .padding(top = CouiPageDefaults.groupSpacing)
            .clip(CouiShape(LocalCardCornerRadius.current ?: CouiCardRadius))
            .background(CouiTheme.colorScheme.card),
        content = content,
    )
}

@Composable
internal fun CouiPreferenceLink(
    title: String,
    summary: String? = null,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    PreferenceItem(title, summary, icon, enabled, onClick = onClick) { Chevron() }
}

@Composable
internal fun CouiPreferenceSwitch(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    summary: String? = null,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    val interactions = remember { MutableInteractionSource() }
    PreferenceItem(
        title, summary, icon, enabled,
        modifier = Modifier
            .couiButtonFeedback(CouiTheme.isDark, interactions, enabled, list = true)
            .toggleable(checked, interactions, indication = null, enabled = enabled, role = Role.Switch,
                onValueChange = onCheckedChange),
    ) {
        Switch(
            modifier = Modifier.padding(start = 12.dp),
            checked = checked,
            enabled = enabled,
            onCheckedChange = null,
            onDragCheckedChange = onCheckedChange,
        )
    }
}

@Composable
internal fun CouiPreferenceChoice(
    title: String,
    items: List<String>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    summary: String? = null,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    val available = enabled && items.isNotEmpty()
    var expanded by remember(available) { mutableStateOf(false) }
    val anchor = rememberCouiMenuAnchor()
    val source = remember { MutableInteractionSource() }
    Box {
        PreferenceItem(
            title, summary, icon, available,
            modifier = Modifier.couiMenuAnchor(anchor)
                .couiButtonFeedback(CouiTheme.isDark, source, available, list = true, hoverLocked = expanded)
                .clickable(source, null, available, role = Role.Button) {
                    anchor.open { expanded = true }
                },
        ) {
            Row(
                modifier = Modifier.padding(start = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    modifier = Modifier.widthIn(max = 132.dp),
                    text = items.getOrNull(selectedIndex).orEmpty(),
                    kind = CouiTextKind.ItemValue,
                    color = CouiTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End,
                )
                CouiIcon(Icons.Rounded.UnfoldMore, null, Modifier.size(20.dp),
                    tint = CouiTheme.colorScheme.onSurface.copy(alpha = 0.36f))
            }
        }
        Menu(
            anchor = anchor,
            expanded = expanded,
            onDismissRequest = { expanded = false },
            items = items.mapIndexed { index, name -> CouiMenuItem(index, name, selected = index == selectedIndex) },
            onItemClick = {
                expanded = false
                onItemSelected(it.value)
            },
            showSelectionCheckmark = true,
        )
    }
}

@Composable
private fun PreferenceItem(
    title: String,
    summary: String?,
    icon: ImageVector?,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit,
) {
    val colors = CouiTheme.colorScheme
    Item(
        modifier = modifier.alpha(if (enabled) 1f else 0.45f),
        icon = icon?.let { vector ->
            {
                CouiIcon(vector, null, Modifier.size(24.dp), tint = colors.accentOnSurface)
            }
        },
        iconSize = 24.dp,
        enabled = enabled,
        onClick = onClick,
        trailing = trailing,
        summary = summary?.let { { Text(text = it, kind = CouiTextKind.ItemSummary, color = colors.onSurfaceVariant) } },
    ) {
        Text(text = title, kind = CouiTextKind.ItemTitle)
    }
}

@Composable
private fun Chevron() {
    CouiIcon(
        Icons.AutoMirrored.Rounded.KeyboardArrowRight, null,
        modifier = Modifier.size(20.dp), tint = CouiTheme.colorScheme.onSurfaceVariant,
    )
}
