package com.plantpal.app.data.model

/**
 * Model representing a single disease or pest classification hypothesis.
 */
data class Prediction(
    val classKey: String,
    val displayName: String,
    val confidence: Float,
    val crop: String,
    val type: String
) {
    val confidencePercent: Int
        get() = (confidence * 100).toInt().coerceIn(0, 100)
}
