package com.ditekmax.subtrack.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale

@Composable
fun SubTrackBackground(
    modifier: Modifier = Modifier,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val mint = if (darkTheme) DarkAuraMint else LightAuraMint
    val lilac = if (darkTheme) DarkAuraLilac else LightAuraLilac
    val rose = if (darkTheme) DarkAuraRose else LightAuraRose

    Box(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawAura(rose, 0.16f, 1.10f, 0.80f * 0.70f, 0.50f * 0.70f)
            drawAura(lilac, 1.12f, 0.30f, 0.90f * 0.70f, 0.45f * 0.70f)
            drawAura(mint, -0.14f, 0.01f, 0.96f * 0.68f, 0.54f * 0.68f)
        }

        content()
    }
}

private fun DrawScope.drawAura(
    color: Color,
    centerX: Float,
    centerY: Float,
    radiusX: Float,
    radiusY: Float
) {
    val center = Offset(size.width * centerX, size.height * centerY)
    val horizontalRadius = size.width * radiusX
    val verticalRadius = size.height * radiusY

    if (horizontalRadius <= 0f || verticalRadius <= 0f) return

    scale(
        scaleX = 1f,
        scaleY = verticalRadius / horizontalRadius,
        pivot = center
    ) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(color, color.copy(alpha = 0f)),
                center = center,
                radius = horizontalRadius
            ),
            radius = horizontalRadius,
            center = center
        )
    }
}