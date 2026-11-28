package personal.notes.touch.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

/**
 * True continuous-curvature squircle (superellipse, n = 4.0) for top-bar button
 * press/hover ripples and active-state highlights.
 */
val SquircleButtonShape: Shape = GenericShape { size, _ ->
    val rx = size.width * 0.5f
    val ry = size.height * 0.5f
    val cx = rx
    val cy = ry
    val exponent = 2.0 / 4.2 // superellipse n = 4.2
    val steps = 64
    for (i in 0..steps) {
        val theta = (2.0 * PI * i) / steps
        val ct = cos(theta)
        val st = sin(theta)
        val x = cx + (rx * sign(ct) * abs(ct).pow(exponent)).toFloat()
        val y = cy + (ry * sign(st) * abs(st).pow(exponent)).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

/**
 * Top-bar icon button whose press ripple, hover highlight, and active background
 * are clipped to [SquircleButtonShape] instead of Material 3's default circular ripple.
 */
@Composable
fun SquircleTopBarButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selected: Boolean = false,
    selectedContainerColor: Color = Color(0x1FFF6B35),
    buttonSize: Dp = 40.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val bgColor = if (selected) selectedContainerColor else Color.Transparent
    Box(
        modifier = modifier
            .size(buttonSize)
            .clip(SquircleButtonShape)
            .background(bgColor, SquircleButtonShape)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center,
        content = content
    )
}
