package com.example.echoproof.sensor

import android.util.Log
import kotlin.math.abs
import kotlin.math.sqrt

data class SensorReading(
    val timestamp: Long,
    val accX: Float,
    val accY: Float,
    val accZ: Float,
    val gyroX: Float,
    val gyroY: Float,
    val gyroZ: Float
) {
    val totalAcceleration: Float
        get() = sqrt(accX * accX + accY * accY + accZ * accZ)

    val totalAngularVelocity: Float
        get() = sqrt(gyroX * gyroX + gyroY * gyroY + gyroZ * gyroZ)
}

data class DetectionResult(
    val isImpactDetected: Boolean,
    val confidence: Int,
    val evidenceStrength: Int,
    val peakMotion: Float,
    val peakGyro: Float,
    val eventType: String
)

class ImpactDetector {
    private var lastIncidentTimestamp: Long = 0
    private val incidentCooldownMs = 6000L // 6-second lock to prevent duplicate incident thrashing

    fun evaluateWindow(
        recentReadings: List<SensorReading>,
        sensitivity: String,
        audioShockDetected: Boolean = false
    ): DetectionResult {
        if (recentReadings.isEmpty()) {
            return DetectionResult(false, 0, 0, 0f, 0f, "NONE")
        }

        val now = System.currentTimeMillis()
        if (now - lastIncidentTimestamp < incidentCooldownMs) {
            // Under cooldown lock
            return DetectionResult(false, 0, 0, 0f, 0f, "COOLDOWN")
        }

        val (baseThreshold, jerkThreshold) = when (sensitivity.uppercase()) {
            "HIGH" -> Pair(15.0f, 45.0f)
            "LOW" -> Pair(26.0f, 90.0f)
            else -> Pair(19.0f, 65.0f) // BALANCED / MEDIUM
        }

        var maxAcc = 0f
        var maxGyro = 0f
        var maxJerk = 0f
        var freefallDetected = false

        for (i in recentReadings.indices) {
            val r = recentReadings[i]
            if (r.totalAcceleration > maxAcc) maxAcc = r.totalAcceleration
            if (r.totalAngularVelocity > maxGyro) maxGyro = r.totalAngularVelocity

            // Near weightlessness prior to impact indicates drop/fall
            if (r.totalAcceleration < 3.0f) {
                freefallDetected = true
            }

            if (i > 0) {
                val prev = recentReadings[i - 1]
                val dt = (r.timestamp - prev.timestamp) / 1000f
                if (dt in 0.005f..0.2f) {
                    val jerk = abs(r.totalAcceleration - prev.totalAcceleration) / dt
                    if (jerk > maxJerk) maxJerk = jerk
                }
            }
        }

        val motionExceeded = maxAcc >= baseThreshold
        val jerkExceeded = maxJerk >= jerkThreshold
        val rotationExceeded = maxGyro >= 3.8f

        // Multi-sensor correlation check
        val isCandidate = motionExceeded || (jerkExceeded && maxAcc >= (baseThreshold * 0.75f)) || (maxAcc >= (baseThreshold * 0.8f) && (audioShockDetected || rotationExceeded))

        if (isCandidate) {
            Log.d("EchoProof", "[EchoProof] Impact candidate detected (peakMotion: %.2f m/s², peakGyro: %.2f rad/s, maxJerk: %.1f m/s³)".format(maxAcc, maxGyro, maxJerk))

            // Multi-sensor confirmation scoring
            var confidence = 70
            if (motionExceeded) confidence += 12
            if (jerkExceeded) confidence += 8
            if (rotationExceeded) confidence += 6
            if (freefallDetected) confidence += 8
            if (audioShockDetected) confidence += 10
            confidence = confidence.coerceIn(75, 98)

            var strength = 72
            if (recentReadings.size >= 8) strength += 10
            if (rotationExceeded) strength += 6
            if (audioShockDetected) strength += 6
            if (freefallDetected) strength += 6
            strength = strength.coerceIn(70, 96)

            val eventType = if (freefallDetected || maxGyro > 5.5f) "FALL" else "IMPACT"

            lastIncidentTimestamp = now
            Log.d("EchoProof", "[EchoProof] Incident confirmed (Type: $eventType, Confidence: $confidence%, Strength: $strength/100)")

            return DetectionResult(
                isImpactDetected = true,
                confidence = confidence,
                evidenceStrength = strength,
                peakMotion = maxAcc,
                peakGyro = maxGyro,
                eventType = eventType
            )
        }

        return DetectionResult(
            isImpactDetected = false,
            confidence = 0,
            evidenceStrength = 0,
            peakMotion = maxAcc,
            peakGyro = maxGyro,
            eventType = "NONE"
        )
    }

    fun resetCooldown() {
        lastIncidentTimestamp = 0
    }
}
