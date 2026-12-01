package com.plantpal.app.ml

import android.graphics.Bitmap
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * ImagePreprocessor: Center crops, resizes to 224x224, and normalizes bitmap into Float32 ByteBuffer
 * matching MobileNetV2 input conventions.
 */
object ImagePreprocessor {

    const val INPUT_SIZE = 224
    private const val PIXEL_CHANNELS = 3 // R, G, B
    private const val BYTES_PER_FLOAT = 4

    /**
     * Center-crops a bitmap to a square aspect ratio.
     */
    fun centerCrop(bitmap: Bitmap): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        val newDimension = width.coerceAtMost(height)

        val cropX = (width - newDimension) / 2
        val cropY = (height - newDimension) / 2

        return Bitmap.createBitmap(bitmap, cropX, cropY, newDimension, newDimension)
    }

    /**
     * Resizes bitmap to model input size (224x224).
     */
    fun resize(bitmap: Bitmap, targetSize: Int = INPUT_SIZE): Bitmap {
        return Bitmap.createScaledBitmap(bitmap, targetSize, targetSize, true)
    }

    /**
     * Converts bitmap into normalized Direct ByteBuffer for TensorFlow Lite.
     * Normalized between [-1.0f, 1.0f] for MobileNetV2.
     */
    fun bitmapToByteBuffer(bitmap: Bitmap): ByteBuffer {
        val byteBuffer = ByteBuffer.allocateDirect(1 * INPUT_SIZE * INPUT_SIZE * PIXEL_CHANNELS * BYTES_PER_FLOAT)
        byteBuffer.order(ByteOrder.nativeOrder())
        byteBuffer.rewind()

        val intValues = IntArray(INPUT_SIZE * INPUT_SIZE)
        bitmap.getPixels(intValues, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)

        var pixelIndex = 0
        for (i in 0 until INPUT_SIZE) {
            for (j in 0 until INPUT_SIZE) {
                val pixel = intValues[pixelIndex++]

                val r = (pixel shr 16 and 0xFF)
                val g = (pixel shr 8 and 0xFF)
                val b = (pixel and 0xFF)

                // MobileNetV2 normalization: (pixel - 127.5) / 127.5 => range [-1.0, 1.0]
                byteBuffer.putFloat((r - 127.5f) / 127.5f)
                byteBuffer.putFloat((g - 127.5f) / 127.5f)
                byteBuffer.putFloat((b - 127.5f) / 127.5f)
            }
        }

        byteBuffer.rewind()
        return byteBuffer
    }
}
