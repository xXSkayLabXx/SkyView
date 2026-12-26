package com.example.skyview.presentation.search

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp

@Composable
internal fun CityIllustration() {
    val colors = MaterialTheme.colorScheme
    Canvas(Modifier.width(252.dp).aspectRatio(2f)) {
        scale(size.width / 252f, pivot = Offset.Zero) {
            val sun = Offset(160f, 45f)
            drawCircle(colors.tertiaryContainer.copy(alpha = 0.18f), 43f, sun)
            drawCircle(colors.tertiaryContainer, 31f, sun)

            val ridge = Path().apply {
                moveTo(8f, 107f)
                lineTo(56f, 56f)
                lineTo(88f, 83f)
                lineTo(127f, 48f)
                lineTo(169f, 86f)
                lineTo(199f, 62f)
                lineTo(244f, 107f)
                close()
            }
            drawPath(ridge, colors.secondaryContainer)

            fun tower(x: Float, height: Float, shade: Color) {
                val top = 107f - height
                drawRect(shade, Offset(x, top), Size(25f, height))
                drawRect(colors.onPrimaryContainer.copy(alpha = 0.16f), Offset(x + 18, top), Size(7f, height))
                for (row in 0 until (height / 10).toInt()) {
                    val y = top + 5 + row * 10
                    drawRect(colors.surface, Offset(x + 4, y), Size(4f, 4f))
                    drawRect(colors.tertiaryContainer, Offset(x + 11, y), Size(4f, 4f))
                }
            }
            tower(45f, 31f, colors.secondary)
            tower(73f, 55f, colors.primary)
            tower(101f, 39f, colors.secondary)
            tower(129f, 26f, colors.primary)
            tower(157f, 46f, colors.secondary)
            tower(185f, 23f, colors.primary)
            drawLine(colors.primary, Offset(16f, 108f), Offset(236f, 108f), 3f, StrokeCap.Round)
            drawLine(colors.secondary.copy(alpha = 0.35f), Offset(84f, 118f), Offset(165f, 118f), 3f, StrokeCap.Round)

            for (center in listOf(Offset(65f, 30f), Offset(204f, 49f))) {
                drawCircle(colors.surface, 11f, center)
                drawCircle(colors.surface, 8f, center + Offset(-12f, 3f))
                drawCircle(colors.surface, 7f, center + Offset(12f, 4f))
                drawLine(colors.surface, center + Offset(-20f, 9f), center + Offset(20f, 9f), 4f, StrokeCap.Round)
            }
        }
    }
}
