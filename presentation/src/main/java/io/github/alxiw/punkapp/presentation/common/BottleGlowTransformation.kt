package io.github.alxiw.punkapp.presentation.common

import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Paint
import androidx.annotation.ColorInt
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.createBitmap
import coil.request.ImageRequest
import coil.size.Size
import coil.transform.Transformation
import kotlin.math.ceil

/**
 * Draws a soft contour glow around the alpha silhouette of a transparent bottle image,
 * matching the CSS drop-shadow effect used by the web client in dark theme.
 */
internal class BottleGlowTransformation(
    @param:ColorInt private val glowColor: Int,
    private val radiusFraction: Float = DEFAULT_RADIUS_FRACTION,
) : Transformation {

    override val cacheKey: String = "bottle_glow_${glowColor}_$radiusFraction"

    override suspend fun transform(input: Bitmap, size: Size): Bitmap {
        val source = if (input.config == Bitmap.Config.HARDWARE) {
            input.copy(Bitmap.Config.ARGB_8888, false)
        } else {
            input
        }

        val radius = computeGlowRadius(source.width, source.height, radiusFraction)
        val alphaOffset = IntArray(2)
        val blurPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            maskFilter = BlurMaskFilter(radius, BlurMaskFilter.Blur.NORMAL)
        }
        val alphaBitmap = source.extractAlpha(blurPaint, alphaOffset)

        val pad = computeSymmetricPadding(
            sourceWidth = source.width,
            sourceHeight = source.height,
            alphaWidth = alphaBitmap.width,
            alphaHeight = alphaBitmap.height,
            offsetX = alphaOffset[0],
            offsetY = alphaOffset[1],
        )

        val output = createBitmap(
            width = source.width + pad * 2,
            height = source.height + pad * 2,
        )
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = glowColor
        }

        Canvas(output).apply {
            drawBitmap(
                alphaBitmap,
                (pad + alphaOffset[0]).toFloat(),
                (pad + alphaOffset[1]).toFloat(),
                glowPaint,
            )
            drawBitmap(source, pad.toFloat(), pad.toFloat(), null)
        }

        alphaBitmap.recycle()
        if (source !== input) source.recycle()

        return output
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is BottleGlowTransformation) return false
        return glowColor == other.glowColor && radiusFraction == other.radiusFraction
    }

    override fun hashCode(): Int {
        var result = glowColor
        result = 31 * result + radiusFraction.hashCode()
        return result
    }

    companion object {
        const val DEFAULT_RADIUS_FRACTION = 0.045f
    }
}

internal fun ImageRequest.Builder.applyBottleGlow(glowColor: Color?): ImageRequest.Builder =
    if (glowColor != null) {
        allowHardware(false)
            .transformations(BottleGlowTransformation(glowColor.toArgb()))
    } else {
        this
    }

internal fun computeGlowRadius(
    width: Int,
    height: Int,
    radiusFraction: Float = BottleGlowTransformation.DEFAULT_RADIUS_FRACTION,
): Float = ceil(maxOf(width, height) * radiusFraction).coerceAtLeast(1f)

internal fun computeSymmetricPadding(
    sourceWidth: Int,
    sourceHeight: Int,
    alphaWidth: Int,
    alphaHeight: Int,
    offsetX: Int,
    offsetY: Int,
): Int {
    val left = (-offsetX).coerceAtLeast(0)
    val top = (-offsetY).coerceAtLeast(0)
    val right = (offsetX + alphaWidth - sourceWidth).coerceAtLeast(0)
    val bottom = (offsetY + alphaHeight - sourceHeight).coerceAtLeast(0)
    return maxOf(left, top, right, bottom)
}
