package me.weishu.kernelsu.ui.component.coui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.itos.coui.theme.CouiTheme
import kotlin.math.cos

@Composable
internal fun CouiProgressIndicator(modifier: Modifier = Modifier) {
    val phase by rememberInfiniteTransition(label = "Loading").animateFloat(
        0f, 1f, infiniteRepeatable(tween(1350, easing = LinearEasing)), label = "Arc",
    )
    val color = CouiTheme.colorScheme.onSurface
    Canvas(modifier.size(28.dp).progressSemantics()) {
        val stroke = 2.dp.toPx()
        val sweep = 145f - 95f * cos(phase * 2f * Math.PI).toFloat()
        drawArc(color, startAngle = 360f * phase - sweep / 2, sweepAngle = sweep, useCenter = false,
            topLeft = Offset(stroke / 2, stroke / 2), size = Size(size.width - stroke, size.height - stroke),
            style = Stroke(width = stroke, cap = StrokeCap.Round))
    }
}
