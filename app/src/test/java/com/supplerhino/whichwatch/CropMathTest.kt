package com.supplerhino.whichwatch

import com.supplerhino.whichwatch.data.squareCrop
import org.junit.Assert.assertEquals
import org.junit.Test

class CropMathTest {

    @Test
    fun landscapeImageAtZoomOneCentresTheShortEdge() {
        val window = squareCrop(width = 1000, height = 500, focalX = 0.5f, focalY = 0.5f, zoom = 1f)
        assertEquals(500f, window.side, 0.001f)
        assertEquals(250f, window.left, 0.001f)
        assertEquals(0f, window.top, 0.001f)
    }

    @Test
    fun portraitImageAtZoomOneUsesFullWidth() {
        val window = squareCrop(width = 500, height = 1000, focalX = 0.5f, focalY = 0.5f, zoom = 1f)
        assertEquals(500f, window.side, 0.001f)
        assertEquals(0f, window.left, 0.001f)
        assertEquals(250f, window.top, 0.001f)
    }

    @Test
    fun zoomShrinksTheWindowAroundTheFocalPoint() {
        val window = squareCrop(width = 1000, height = 500, focalX = 0.5f, focalY = 0.5f, zoom = 2f)
        assertEquals(250f, window.side, 0.001f)
        assertEquals(375f, window.left, 0.001f)
        assertEquals(125f, window.top, 0.001f)
    }

    @Test
    fun focalPointMovesTheWindowAndClampsAtTheEdges() {
        val topLeft = squareCrop(width = 1000, height = 800, focalX = 0f, focalY = 0f, zoom = 1f)
        assertEquals(0f, topLeft.left, 0.001f)
        assertEquals(0f, topLeft.top, 0.001f)
        assertEquals(800f, topLeft.side, 0.001f)

        val bottomRight = squareCrop(width = 1000, height = 800, focalX = 1f, focalY = 1f, zoom = 1f)
        assertEquals(200f, bottomRight.left, 0.001f)
        assertEquals(0f, bottomRight.top, 0.001f)

        val bottomRightPortrait = squareCrop(width = 800, height = 1000, focalX = 1f, focalY = 1f, zoom = 1f)
        assertEquals(0f, bottomRightPortrait.left, 0.001f)
        assertEquals(200f, bottomRightPortrait.top, 0.001f)
    }

    @Test
    fun nonFiniteInputsFallBackToSensibleDefaults() {
        val window = squareCrop(width = 1000, height = 1000, focalX = Float.NaN, focalY = Float.POSITIVE_INFINITY, zoom = Float.NaN)
        assertEquals(1000f, window.side, 0.001f)
        assertEquals(0f, window.left, 0.001f)
        assertEquals(0f, window.top, 0.001f)

        val clamped = squareCrop(width = 1000, height = 1000, focalX = 2f, focalY = -1f, zoom = 100f)
        assertEquals(125f, clamped.side, 0.001f)
        assertEquals(875f, clamped.left, 0.001f)
        assertEquals(0f, clamped.top, 0.001f)
    }
}
