package com.supplerhino.whichwatch.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.supplerhino.whichwatch.data.WatchStatus
import com.supplerhino.whichwatch.ui.theme.WWColors
import com.supplerhino.whichwatch.ui.theme.WWTheme
import com.supplerhino.whichwatch.ui.theme.WWType

/**
 * Round chapter-ring bezel with the status triangle fitted inside the rim.
 * Full size (tiles and cards) carries the double rim and 12 hour ticks; compact
 * size (rankings, dust and sell rows, legend) uses a thicker single rim.
 *
 * The keyline around the triangle is mandatory: it carries non-text contrast on
 * every surface, so the marker never relies on fill colour alone.
 *
 * [content] is the photo or monogram placed inside the ring. Set [describe] to
 * false when an enclosing row or tile already announces the status, so TalkBack
 * doesn't read it twice.
 */
@Composable
fun WatchBezel(
    status: WatchStatus,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    compact: Boolean = false,
    onSelected: Boolean = false,
    onPlumPanel: Boolean = false,
    describe: Boolean = true,
    colors: WWColors = WWTheme.colors,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val ring = if (onPlumPanel) colors.bezelRingOnPlumPanel else colors.bezelRing
    val edge = when {
        onSelected -> colors.markEdgeOnSelected
        onPlumPanel -> colors.markEdgeOnPlumPanel
        else -> colors.markEdge
    }
    val fill = when (status) {
        WatchStatus.WornRecently -> colors.markTop
        WatchStatus.CollectingDust -> colors.markLeft
        WatchStatus.SellPrompt -> colors.markBottom
        WatchStatus.NeverWorn -> colors.markRight
    }
    val semanticsModifier = if (describe) {
        Modifier.semantics {
            contentDescription = status.spoken
            role = Role.Image
        }
    } else {
        Modifier.clearAndSetSemantics {}
    }
    Box(
        modifier = modifier
            .size(size)
            .then(semanticsModifier),
        contentAlignment = Alignment.Center,
    ) {
        content()
        Canvas(Modifier.size(size)) {
            drawBezel(status, compact, ring, edge, fill)
        }
    }
}

private fun DrawScope.drawBezel(
    status: WatchStatus,
    compact: Boolean,
    ring: Color,
    edge: Color,
    fill: Color,
) {
    val s = size.minDimension / 96f
    fun circle(radius: Float, width: Float) {
        drawCircle(color = ring, radius = radius * s, style = Stroke(width = width * s))
    }

    if (compact) {
        circle(45f, 4.5f)
    } else {
        circle(45.5f, 1.4f)
        circle(34.5f, 1.6f)
        for (i in 1 until 12) {
            val angle = Math.toRadians(i * 30.0)
            val sin = kotlin.math.sin(angle).toFloat()
            val cos = kotlin.math.cos(angle).toFloat()
            drawLine(
                color = ring,
                start = Offset(48f * s + 38.4f * s * sin, 48f * s - 38.4f * s * cos),
                end = Offset(48f * s + 42.2f * s * sin, 48f * s - 42.2f * s * cos),
                strokeWidth = 1.8f * s,
            )
        }
    }

    val marker = Path().apply {
        if (compact) {
            moveTo(40f * s, 5.8f * s)
            lineTo(56f * s, 5.8f * s)
            lineTo(48f * s, 18.6f * s)
        } else {
            moveTo(41.6f * s, 4.8f * s)
            lineTo(54.4f * s, 4.8f * s)
            lineTo(48f * s, 13.4f * s)
        }
        close()
    }
    rotate(degrees = status.rotation, pivot = Offset(48f * s, 48f * s)) {
        // Stroke first, fill second: matches SVG paint-order: stroke fill so
        // the keyline stays visible around the outside of the triangle.
        drawPath(marker, color = edge, style = Stroke(width = 3.2f * s, join = StrokeJoin.Round))
        drawPath(marker, color = fill)
    }
}

/**
 * 2x2 key explaining the four bezel markers. Visible text carries the meaning;
 * the miniature bezels are decorative here so TalkBack reads each state once.
 */
@Composable
fun MarkerKey(
    modifier: Modifier = Modifier,
    onPlumPanel: Boolean = false,
    colors: WWColors = WWTheme.colors,
) {
    val labelColor = if (onPlumPanel) colors.onPlumMeta else colors.meta
    val discColor = if (onPlumPanel) colors.plumPanel else colors.panel
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        WatchStatus.entries.forEach { status ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(Modifier.clearAndSetSemantics {}) {
                    WatchBezel(
                        status = status,
                        compact = true,
                        size = 32.dp,
                        onPlumPanel = onPlumPanel,
                        colors = colors,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(19.dp)
                                .clip(CircleShape)
                                .background(discColor),
                        )
                    }
                }
                Text(
                    text = status.keyLabel,
                    style = WWType.labelSmall,
                    color = labelColor,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
