package io.github.alxiw.punkapp.presentation.common

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

internal class BottleGlowTransformationTest {

    @Test
    @DisplayName("Cache key distinguishes glow color and radius")
    fun cacheKeyDependsOnParameters() {
        val a = BottleGlowTransformation(glowColor = 0xA6E8F0F4.toInt(), radiusFraction = 0.045f)
        val b = BottleGlowTransformation(glowColor = 0xA6E8F0F4.toInt(), radiusFraction = 0.045f)
        val differentColor = BottleGlowTransformation(glowColor = 0x80FFFFFF.toInt(), radiusFraction = 0.045f)
        val differentRadius = BottleGlowTransformation(glowColor = 0xA6E8F0F4.toInt(), radiusFraction = 0.06f)

        assertEquals(a, b)
        assertEquals(a.cacheKey, b.cacheKey)
        assertNotEquals(a.cacheKey, differentColor.cacheKey)
        assertNotEquals(a.cacheKey, differentRadius.cacheKey)
    }

    @Test
    @DisplayName("Glow radius scales proportionally with largest dimension and clamps to 1px")
    fun computesGlowRadius() {
        assertEquals(1f, computeGlowRadius(width = 10, height = 10, radiusFraction = 0.01f))
        assertEquals(11f, computeGlowRadius(width = 80, height = 225, radiusFraction = 0.045f))
        assertEquals(49f, computeGlowRadius(width = 480, height = 1080, radiusFraction = 0.045f))
    }

    @Test
    @DisplayName("Symmetric padding covers the largest blur overhang")
    fun computesSymmetricPadding() {
        val padding = computeSymmetricPadding(
            sourceWidth = 100,
            sourceHeight = 300,
            alphaWidth = 140,
            alphaHeight = 350,
            offsetX = -18,
            offsetY = -22,
        )
        // left=18, top=22, right=22, bottom=28
        assertEquals(28, padding)
    }
}
