package com.supplerhino.whichwatch.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.supplerhino.whichwatch.ui.theme.Brand
import kotlin.math.cos
import kotlin.math.sin

/**
 * The Mint Dial porcelain-dial emblem: ink chapter ring, gold 12 o'clock bar,
 * petrol hands and a plum small-seconds hand. Geometry matches emblemB on the
 * concept board (96-unit viewBox) and the launcher icon generator.
 */
@Composable
fun BrandMark(
    size: Dp,
    modifier: Modifier = Modifier,
    inverse: Boolean = false,
) {
    val dial = if (inverse) Brand.DeepPetrol else Brand.DialWhite
    val ink = if (inverse) Brand.PaleMint else Brand.DeepPetrol
    val accent = if (inverse) Brand.Gold else Brand.Plum
    val barColour = Brand.Gold

    Canvas(modifier.size(size)) {
        val u = this.size.minDimension / 96f
        val c = Offset(48f * u, 48f * u)
        fun polarFrom(origin: Offset, r: Float, deg: Float): Offset {
            val a = Math.toRadians(deg.toDouble())
            return Offset(origin.x + r * u * sin(a).toFloat(), origin.y - r * u * cos(a).toFloat())
        }
        fun polar(r: Float, deg: Float): Offset = polarFrom(c, r, deg)

        drawCircle(dial, radius = 45f * u, center = c)
        drawCircle(ink, radius = 44f * u, center = c, style = Stroke(width = 2f * u))

        // Minute track, leaving the top open for the gold 12 o'clock bar.
        for (i in 0 until 60) {
            if (i == 0 || i == 1 || i == 2 || i == 58 || i == 59) continue
            val big = i % 5 == 0
            val a = polar(if (big) 35.8f else 40.6f, i * 6f)
            val b = polar(43.4f, i * 6f)
            drawLine(
                color = ink.copy(alpha = if (big) 1f else 0.55f),
                start = a,
                end = b,
                strokeWidth = (if (big) 1.8f else 0.7f) * u,
                cap = StrokeCap.Butt,
            )
        }

        val barTopLeft = Offset(43.4f * u, 8.2f * u)
        val barSize = Size(9.2f * u, 6.6f * u)
        drawRoundRect(barColour, topLeft = barTopLeft, size = barSize, cornerRadius = CornerRadius(3f * u, 3f * u))

        val smallCentre = Offset(48f * u, 63.6f * u)
        drawCircle(ink, radius = 6f * u, center = smallCentre, style = Stroke(width = 1.1f * u))
        drawLine(
            color = accent,
            start = smallCentre,
            end = polarFrom(smallCentre, 4.6f, 38f),
            strokeWidth = 1.5f * u,
            cap = StrokeCap.Round,
        )
        drawCircle(accent, radius = 1.1f * u, center = smallCentre)

        // Hands at roughly 10:10.
        drawLine(
            color = ink,
            start = c,
            end = polar(15.5f, 304f),
            strokeWidth = 3.2f * u,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = ink,
            start = c,
            end = polar(25.5f, 60f),
            strokeWidth = 2.4f * u,
            cap = StrokeCap.Round,
        )
        drawCircle(ink, radius = 2.6f * u, center = c)
        drawCircle(dial, radius = 0.9f * u, center = c)
    }
}
