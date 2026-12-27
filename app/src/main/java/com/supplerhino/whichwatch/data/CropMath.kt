package com.supplerhino.whichwatch.data

import kotlin.math.min

/** Square window in source pixels used for the cover crop. */
data class CropWindow(val left: Float, val top: Float, val side: Float)

/**
 * Computes the square crop around a normalised focal point (0..1 of the oriented
 * image) at a zoom of 1..8. Zoom 1 uses the whole short edge; higher zoom shrinks
 * the window around the focal point. The window is clamped inside the image so
 * dragging towards an edge never shows empty space.
 */
fun squareCrop(
    width: Int,
    height: Int,
    focalX: Float,
    focalY: Float,
    zoom: Float,
): CropWindow {
    require(width > 0 && height > 0) { "Image size must be positive" }
    val safeZoom = if (zoom.isFinite()) zoom.coerceIn(1f, 8f) else 1f
    val safeX = if (focalX.isFinite()) focalX.coerceIn(0f, 1f) else 0.5f
    val safeY = if (focalY.isFinite()) focalY.coerceIn(0f, 1f) else 0.5f
    val side = min(width, height) / safeZoom
    val left = (safeX * width - side / 2f).coerceIn(0f, width - side)
    val top = (safeY * height - side / 2f).coerceIn(0f, height - side)
    return CropWindow(left = left, top = top, side = side)
}
