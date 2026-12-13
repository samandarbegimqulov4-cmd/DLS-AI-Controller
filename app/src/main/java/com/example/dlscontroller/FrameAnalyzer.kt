
package com.example.dlscontroller

import android.graphics.Bitmap
import android.graphics.Color
import kotlin.math.max
import kotlin.math.min

/**
 * DLS frame preprocessing and image analysis.
 *
 * This module prepares screenshots for later object detection.
 * It does not independently recognize football players or the ball.
 */
class FrameAnalyzer {

    data class FrameInfo(
        val width: Int,
        val height: Int,
        val timestamp: Long,
        val brightness: Float,
        val contrast: Float,
        val isUsable: Boolean
    )

    data class Region(
        val left: Int,
        val top: Int,
        val right: Int,
        val bottom: Int
    )

    data class ColorStats(
        val red: Float,
        val green: Float,
        val blue: Float
    )

    private var previousTimestamp = 0L
    private var processedFrames = 0L

    fun analyze(bitmap: Bitmap): FrameInfo {
        val width = bitmap.width
        val height = bitmap.height

        if (width <= 0 || height <= 0) {
            return FrameInfo(
                width, height, System.currentTimeMillis(),
                0f, 0f, false
            )
        }

        val stats = calculateColorStats(bitmap)
        val brightness = (
            stats.red * 0.299f +
            stats.green * 0.587f +
            stats.blue * 0.114f
        )

        val contrast = calculateContrast(bitmap)
        val timestamp = System.currentTimeMillis()

        processedFrames++
        previousTimestamp = timestamp

        return FrameInfo(
            width = width,
            height = height,
            timestamp = timestamp,
            brightness = brightness,
            contrast = contrast,
            isUsable = brightness > 0.02f &&
                width >= 160 &&
                height >= 160
        )
    }

    fun calculateColorStats(bitmap: Bitmap): ColorStats {
        val stepX = max(1, bitmap.width / 40)
        val stepY = max(1, bitmap.height / 40)

        var red = 0L
        var green = 0L
        var blue = 0L
        var count = 0L

        var y = 0
        while (y < bitmap.height) {
            var x = 0
            while (x < bitmap.width) {
                val color = bitmap.getPixel(x, y)

                red += Color.red(color)
                green += Color.green(color)
                blue += Color.blue(color)

                count++
                x += stepX
            }
            y += stepY
        }

        if (count == 0L) {
            return ColorStats(0f, 0f, 0f)
        }

        return ColorStats(
            red.toFloat() / (count * 255f),
            green.toFloat() / (count * 255f),
            blue.toFloat() / (count * 255f)
        )
    }

    fun calculateContrast(bitmap: Bitmap): Float {
        val stepX = max(1, bitmap.width / 30)
        val stepY = max(1, bitmap.height / 30)

        var sum = 0f
        var sumSquared = 0f
        var count = 0

        var y = 0
        while (y < bitmap.height) {
            var x = 0
            while (x < bitmap.width) {
                val color = bitmap.getPixel(x, y)

                val gray = (
                    Color.red(color) * 0.299f +
                    Color.green(color) * 0.587f +
                    Color.blue(color) * 0.114f
                ) / 255f

                sum += gray
                sumSquared += gray * gray
                count++

                x += stepX
            }
            y += stepY
        }

        if (count == 0) return 0f

        val mean = sum / count
        val variance = max(
            0f,
            sumSquared / count - mean * mean
        )

        return kotlin.math.sqrt(variance)
    }

    fun cropRegion(
        bitmap: Bitmap,
        region: Region
    ): Bitmap? {
        val left = region.left.coerceIn(0, bitmap.width)
        val top = region.top.coerceIn(0, bitmap.height)
        val right = region.right.coerceIn(0, bitmap.width)
        val bottom = region.bottom.coerceIn(0, bitmap.height)

        if (right <= left || bottom <= top) {
            return null
        }

        return Bitmap.createBitmap(
            bitmap,
            left,
            top,
            right - left,
            bottom - top
        )
    }

    fun normalizeX(x: Float, width: Int): Float {
        if (width <= 0) return 0f
        return (x / width).coerceIn(0f, 1f)
    }

    fun normalizeY(y: Float, height: Int): Float {
        if (height <= 0) return 0f
        return (y / height).coerceIn(0f, 1f)
    }

    fun denormalize(
        point: Point2,
        width: Int,
        height: Int
    ): Pair<Int, Int> {
        return Pair(
            (point.x * width).toInt().coerceIn(0, width - 1),
            (point.y * height).toInt().coerceIn(0, height - 1)
        )
    }

    fun getProcessedFrameCount(): Long {
        return processedFrames
    }

    fun getLastTimestamp(): Long {
        return previousTimestamp
    }

    fun reset() {
        processedFrames = 0L
        previousTimestamp = 0L
    }
}
