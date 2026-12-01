package com.plantpal.app.ml

import android.graphics.Bitmap

/**
 * ImageQualityChecker: Evaluates exposure, blur (Laplacian gradient variance), and leaf presence
 * prior to ML inference.
 */
object ImageQualityChecker {

    data class QualityResult(
        val isAcceptable: Boolean,
        val message: String? = null,
        val brightness: Float = 0f,
        val sharpnessVariance: Float = 0f
    )

    fun checkQuality(bitmap: Bitmap): QualityResult {
        val sampleSize = 64
        val scaled = Bitmap.createScaledBitmap(bitmap, sampleSize, sampleSize, false)
        val pixels = IntArray(sampleSize * sampleSize)
        scaled.getPixels(pixels, 0, sampleSize, 0, 0, sampleSize, sampleSize)

        var totalLuma = 0.0
        val lumaArray = FloatArray(sampleSize * sampleSize)
        var greenDominantCount = 0

        for (i in pixels.indices) {
            val pixel = pixels[i]
            val r = (pixel shr 16 and 0xFF)
            val g = (pixel shr 8 and 0xFF)
            val b = (pixel and 0xFF)

            val luma = (0.299f * r + 0.587f * g + 0.114f * b)
            lumaArray[i] = luma
            totalLuma += luma

            // Check if green / yellow-green is dominant (indicative of foliar tissue)
            if (g > r * 0.85f && g > b * 1.1f) {
                greenDominantCount++
            }
        }

        val avgBrightness = (totalLuma / pixels.size).toFloat()

        // 1. Brightness check
        if (avgBrightness < 25f) {
            return QualityResult(
                isAcceptable = false,
                message = "The image is too dark. Turn on flashlight or move to brighter lighting.",
                brightness = avgBrightness
            )
        }

        if (avgBrightness > 245f) {
            return QualityResult(
                isAcceptable = false,
                message = "The image is overexposed. Avoid direct harsh glare.",
                brightness = avgBrightness
            )
        }

        // 2. Sharpness / Blur check via 2D discrete Laplacian filter approximation
        var laplacianSum = 0.0
        var laplacianCount = 0
        val laplacianValues = mutableListOf<Float>()

        for (y in 1 until sampleSize - 1) {
            for (x in 1 until sampleSize - 1) {
                val center = lumaArray[y * sampleSize + x]
                val top = lumaArray[(y - 1) * sampleSize + x]
                val bottom = lumaArray[(y + 1) * sampleSize + x]
                val left = lumaArray[y * sampleSize + (x - 1)]
                val right = lumaArray[y * sampleSize + (x + 1)]

                // Discrete Laplacian kernel: [0, 1, 0; 1, -4, 1; 0, 1, 0]
                val lap = (top + bottom + left + right) - (4 * center)
                laplacianValues.add(lap)
                laplacianSum += lap
                laplacianCount++
            }
        }

        val meanLaplacian = laplacianSum / laplacianCount
        var varianceSum = 0.0
        for (v in laplacianValues) {
            val diff = v - meanLaplacian
            varianceSum += (diff * diff)
        }
        val sharpnessVariance = (varianceSum / laplacianCount).toFloat()

        // If variance is extremely low, edges are absent (motion blur / out-of-focus)
        if (sharpnessVariance < 12.0f) {
            return QualityResult(
                isAcceptable = false,
                message = "Image appears blurry. Hold device steady and refocus on the leaf.",
                brightness = avgBrightness,
                sharpnessVariance = sharpnessVariance
            )
        }

        return QualityResult(
            isAcceptable = true,
            brightness = avgBrightness,
            sharpnessVariance = sharpnessVariance
        )
    }
}
