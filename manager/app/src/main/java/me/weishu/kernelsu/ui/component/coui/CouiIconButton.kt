package me.weishu.kernelsu.ui.component.coui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.itos.coui.effect.couiButtonFeedback
import com.itos.coui.shape.CouiCapsuleShape
import com.itos.coui.theme.CouiTheme
import com.itos.coui.theme.LocalCouiContentColor

@Composable
internal fun CouiIcon(
    icon: ImageVector,
    description: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalCouiContentColor.current.takeOrElse { CouiTheme.colorScheme.onSurface },
) {
    Image(icon, description, modifier, colorFilter = ColorFilter.tint(tint))
}

@Composable
internal fun CouiIconButton(
    icon: ImageVector,
    description: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val interactions = remember { MutableInteractionSource() }
    Box(
        modifier = modifier.size(48.dp).clip(CouiCapsuleShape)
            .background(CouiTheme.colorScheme.container)
            .couiButtonFeedback(CouiTheme.isDark, interactions, enabled)
            .clickable(interactions, indication = null, enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        CouiIcon(icon, description, Modifier.size(24.dp).alpha(if (enabled) 1f else 0.4f))
    }
}
