package me.weishu.kernelsu.ui.component.bottombar

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuOpen
import androidx.compose.material.icons.filled.Menu
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.itos.coui.shape.CouiCapsuleShape
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiTheme
import me.weishu.kernelsu.Natives
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.repository.SettingsRepositoryImpl
import me.weishu.kernelsu.ui.LocalMainPagerState
import me.weishu.kernelsu.ui.component.coui.CouiIconButton

@Composable
internal fun NavigationRailCoui(badges: NavigationBadgeState) {
    if (!Natives.isFullFeatured()) return
    val repository = remember { SettingsRepositoryImpl() }
    var expanded by remember { mutableStateOf(repository.navigationRailExpanded) }
    val pager = LocalMainPagerState.current
    val colors = CouiTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxHeight().background(colors.background)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Start + WindowInsetsSides.Vertical))
            .animateContentSize().width(if (expanded) 176.dp else 76.dp)
            .padding(horizontal = 8.dp, vertical = 12.dp).selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CouiIconButton(
            icon = if (expanded) Icons.AutoMirrored.Filled.MenuOpen else Icons.Filled.Menu,
            description = stringResource(if (expanded) R.string.nav_rail_collapse else R.string.nav_rail_expand),
            onClick = {
                expanded = !expanded
                repository.navigationRailExpanded = expanded
            },
        )
        LocalBottomBarDestinations.current.forEachIndexed { index, destination ->
            val selected = index == pager.selectedPage
            val label = stringResource(destination.label)
            val color = if (selected) colors.accentOnSurface else colors.onSurfaceVariant
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(CouiCapsuleShape)
                    .background(if (selected) colors.card else colors.background)
                    .selectable(selected = selected, role = Role.Tab, onClick = { pager.animateToPage(index) })
                    .semantics { contentDescription = label }
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (expanded) Arrangement.spacedBy(12.dp) else Arrangement.Center,
            ) {
                CouiNavigationIcon(if (selected) destination.materialSelected else destination.materialUnselected,
                    color, badgeFor(destination, badges))
                if (expanded) Text(text = label, kind = CouiTextKind.ItemTitle, color = color)
            }
        }
    }
}
