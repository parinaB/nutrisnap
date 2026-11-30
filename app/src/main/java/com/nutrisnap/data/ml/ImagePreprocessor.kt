package com.nutrisnap.data.ml

import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.camera.core.ImageProxy
import java.nio.ByteBuffer
import java.nio.ByteOrder

object ImagePreprocessor {

    const val INPUT_SIZE = 224

    /**
     * Resizes and center-crops a Bitmap to 224x224 for neural network input.
     */
    fun processBitmap(bitmap: Bitmap, rotationDegrees: Int = 0): Bitmap {
        var processed = bitmap
        if (rotationDegrees != 0) {
            val matrix = Matrix().apply { postRotate(rotationDegrees.toFloat()) }
            processed = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        }

        // Center crop to square
        val dimension = minOf(processed.width, processed.height)
        val xOffset = (processed.width - dimension) / 2
        val yOffset = (processed.height - dimension) / 2
        val cropped = Bitmap.createBitmap(processed, xOffset, yOffset, dimension, dimension)

        // Scale to model input size (224x224)
        return Bitmap.createScaledBitmap(cropped, INPUT_SIZE, INPUT_SIZE, true)
    }

    /**
     * Converts a 224x224 RGB Bitmap into a normalized ByteBuffer (float values 0.0f..1.0f).
     */
    fun bitmapToNormalizedBuffer(bitmap: Bitmap): ByteBuffer {
        val buffer = ByteBuffer.allocateDirect(4 * INPUT_SIZE * INPUT_SIZE * 3)
        buffer.order(ByteOrder.nativeOrder())

        val intValues = IntArray(INPUT_SIZE * INPUT_SIZE)
        bitmap.getPixels(intValues, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)

        var pixel = 0
        for (i in 0 until INPUT_SIZE) {
            for (j in 0 until INPUT_SIZE) {
                val value = intValues[pixel++]
                // Normalize to [0, 1]
                val r = ((value shr 16) and 0xFF) / 255.0f
                val g = ((value shr 8) and 0xFF) / 255.0f
                val b = (value and 0xFF) / 255.0f

                buffer.putFloat(r)
                buffer.putFloat(g)
                buffer.putFloat(b)
            }
        }
        buffer.rewind()
        return buffer
    }
}
