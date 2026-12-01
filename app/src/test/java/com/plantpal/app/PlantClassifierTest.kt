package com.plantpal.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for Softmax normalization and Top-K sorting.
 */
class PlantClassifierTest {

    @Test
    fun testSoftmaxCalculation() {
        val logits = floatArrayOf(2.0f, 1.0f, 0.1f)
        var maxLogit = Float.NEGATIVE_INFINITY
        for (v in logits) {
            if (v > maxLogit) maxLogit = v
        }

        val exps = FloatArray(logits.size)
        var expSum = 0.0f
        for (i in logits.indices) {
            val e = Math.exp((logits[i] - maxLogit).toDouble()).toFloat()
            exps[i] = e
            expSum += e
        }

        val probs = FloatArray(logits.size) { exps[it] / expSum }

        // Sum of probabilities must equal ~1.0
        val sum = probs.sum()
        assertEquals(1.0f, sum, 0.001f)
        assertTrue(probs[0] > probs[1])
        assertTrue(probs[1] > probs[2])
    }

    @Test
    fun testTopKSorting() {
        val confidences = listOf(0.12f, 0.85f, 0.03f)
        val sorted = confidences.sortedDescending()
        assertEquals(0.85f, sorted[0], 0.0001f)
        assertEquals(0.12f, sorted[1], 0.0001f)
        assertEquals(0.03f, sorted[2], 0.0001f)
    }
}
