package com.example.echoproof

import com.example.echoproof.sensor.ImpactDetector
import com.example.echoproof.sensor.SensorReading
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ImpactDetectorTest {

    private val detector = ImpactDetector()

    @Test
    fun testNormalMovementNoImpact() {
        val readings = listOf(
            SensorReading(1000, 0f, 0f, 9.8f, 0f, 0f, 0f),
            SensorReading(1050, 0.2f, 0.1f, 9.7f, 0.1f, 0.1f, 0f),
            SensorReading(1100, 0.1f, 0.3f, 9.9f, 0.05f, 0.02f, 0f)
        )

        val result = detector.evaluateWindow(readings, "MEDIUM")
        assertFalse(result.isImpactDetected)
        assertEquals("NONE", result.eventType)
    }

    @Test
    fun testHighAccelerationTriggersImpact() {
        val readings = listOf(
            SensorReading(1000, 0f, 0f, 9.8f, 0f, 0f, 0f),
            SensorReading(1050, 15.0f, 18.0f, 22.0f, 4.0f, 2.5f, 1.2f),
            SensorReading(1100, 2.0f, 1.0f, 8.0f, 0.5f, 0.2f, 0.1f)
        )

        val result = detector.evaluateWindow(readings, "MEDIUM")
        assertTrue(result.isImpactDetected)
        assertTrue(result.confidence >= 75)
        assertTrue(result.evidenceStrength >= 70)
    }

    @Test
    fun testHighRotationalVelocityClassifiedAsFall() {
        val readings = listOf(
            SensorReading(1000, 0f, 0f, 9.8f, 0f, 0f, 0f),
            SensorReading(1050, 12.0f, 15.0f, 14.0f, 6.5f, 4.5f, 3.2f)
        )

        val result = detector.evaluateWindow(readings, "MEDIUM", audioShockDetected = true)
        assertTrue(result.isImpactDetected)
        assertEquals("FALL", result.eventType)
    }
}
