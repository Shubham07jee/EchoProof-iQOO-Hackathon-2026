package com.example.echoproof

import com.example.echoproof.crypto.CryptoEngine
import com.example.echoproof.data.model.EventType
import com.example.echoproof.data.model.EvidenceCapsule
import com.example.echoproof.data.model.SyncState
import com.example.echoproof.data.model.VerificationState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CryptoEngineTest {

    @Test
    fun testSha256Calculation() {
        val input = "EchoProof Cryptographic Design System"
        val hash = CryptoEngine.calculateSha256(input)
        assertNotNull(hash)
        assertEquals(64, hash.length) // 64 hex chars for SHA-256
    }

    @Test
    fun testCanonicalPayloadDeterministic() {
        val payload1 = CryptoEngine.createCanonicalPayload(
            eventNumber = "EP-001245",
            eventType = "IMPACT",
            timestamp = 1757097737000L,
            confidence = 93,
            maxMotion = 28.6f,
            audioPeakDb = 89.4f,
            lat = 37.7833,
            lng = -122.4167,
            prevHash = "0x8F3a...9E2c"
        )

        val payload2 = CryptoEngine.createCanonicalPayload(
            eventNumber = "EP-001245",
            eventType = "IMPACT",
            timestamp = 1757097737000L,
            confidence = 93,
            maxMotion = 28.6f,
            audioPeakDb = 89.4f,
            lat = 37.7833,
            lng = -122.4167,
            prevHash = "0x8F3a...9E2c"
        )

        assertEquals(payload1, payload2)
        assertEquals(CryptoEngine.calculateSha256(payload1), CryptoEngine.calculateSha256(payload2))
    }

    @Test
    fun testVerifyEvidenceCapsuleIntegrity() {
        val timestamp = 1757097737000L
        val canonicalPayload = CryptoEngine.createCanonicalPayload(
            eventNumber = "EP-001245",
            eventType = EventType.IMPACT.name,
            timestamp = timestamp,
            confidence = 93,
            maxMotion = 28.6f,
            audioPeakDb = 89.4f,
            lat = 37.7833,
            lng = -122.4167,
            prevHash = "0x0000000000000000000000000000000000000000000000000000000000000000"
        )
        val correctHash = CryptoEngine.calculateSha256(canonicalPayload)

        val validCapsule = EvidenceCapsule(
            id = "test-uuid-1",
            eventNumber = "EP-001245",
            eventType = EventType.IMPACT,
            timestamp = timestamp,
            confidenceScore = 93,
            evidenceStrength = 89,
            motionMagnitudeMax = 28.6f,
            gyroPeakRads = 6.8f,
            audioPeakDb = 89.4f,
            audioImpulseDetected = true,
            latitude = 37.7833,
            longitude = -122.4167,
            locationAccuracyMeters = 4.1f,
            visualEvidenceUri = null,
            previousEventHash = "0x0000000000000000000000000000000000000000000000000000000000000000",
            recordSha256Hash = correctHash,
            digitalSignatureBase64 = "MOCK_SIG",
            isHardwareBacked = true,
            verificationStatus = VerificationState.VERIFIED,
            syncStatus = SyncState.SYNCED
        )

        val result = CryptoEngine.verifyEvidenceCapsule(validCapsule)
        assertTrue(result.hashMatches)

        // Tamper test: Alter confidence score
        val tamperedCapsule = validCapsule.copy(confidenceScore = 50)
        val tamperedResult = CryptoEngine.verifyEvidenceCapsule(tamperedCapsule)
        assertFalse(tamperedResult.hashMatches)
        assertFalse(tamperedResult.isValid)
    }
}
