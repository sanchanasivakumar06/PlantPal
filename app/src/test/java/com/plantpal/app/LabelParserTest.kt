package com.plantpal.app

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Unit tests for label string parsing and metadata extraction.
 */
class LabelParserTest {

    @Test
    fun testLabelMetadataParsing() {
        val classKey = "tomato_early_blight"
        val parts = classKey.split("_")
        val crop = parts.first().replaceFirstChar { it.uppercase() }

        val type = when {
            classKey.contains("healthy") -> "Healthy"
            classKey.contains("aphid") || classKey.contains("mite") || classKey.contains("whitefl") || classKey.contains("miner") -> "Pest"
            else -> "Disease"
        }

        assertEquals("Tomato", crop)
        assertEquals("Disease", type)
    }

    @Test
    fun testPestClassification() {
        val classKey = "tomato_spider_mites"
        val isPest = classKey.contains("mite") || classKey.contains("aphid")
        assertEquals(true, isPest)
    }

    @Test
    fun testHealthyClassification() {
        val classKey = "potato_healthy"
        val isHealthy = classKey.contains("healthy")
        assertEquals(true, isHealthy)
    }
}
