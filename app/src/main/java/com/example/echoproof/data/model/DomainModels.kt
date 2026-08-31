package com.example.echoproof.data.model

data class LiveSensorState(
    val isWitnessActive: Boolean = false,
    val monitoringStage: MonitoringStage = MonitoringStage.WATCH_MODE,
    val motionAvailable: Boolean = true,
    val motionActive: Boolean = false,
    val currentAcceleration: Float = 9.8f, // m/s^2
    val currentAngularVelocity: Float = 0.0f, // rad/s
    val audioAvailable: Boolean = true,
    val audioActive: Boolean = false,
    val currentRmsDb: Float = 0.0f,
    val locationAvailable: Boolean = true,
    val locationActive: Boolean = false,
    val currentLatitude: Double? = null,
    val currentLongitude: Double? = null,
    val locationAccuracy: Float? = null,
    val cameraAvailable: Boolean = true,
    val cameraActive: Boolean = false,
    val securityKeystoreActive: Boolean = true,
    val isHardwareBacked: Boolean = true,
    val syncConnected: Boolean = true,
    val pendingSyncCount: Int = 0,
    val recentWaveform: List<Float> = emptyList()
)

enum class MonitoringStage(val label: String) {
    WATCH_MODE("WATCH MODE (LOW POWER)"),
    EVENT_CANDIDATE("EVENT CANDIDATE (HIGH FREQ)"),
    EVIDENCE_MODE("EVIDENCE MODE (MULTI-SENSOR CAPTURE)")
}

data class EmergencyContact(
    val id: Long = 0,
    val name: String,
    val phone: String,
    val relationship: String,
    val isPrimary: Boolean = false,
    val notifyOnEmergency: Boolean = true,
    val shareLocationOnEmergency: Boolean = true
)

data class VerificationResult(
    val isValid: Boolean,
    val recordSchemaValid: Boolean,
    val hashMatches: Boolean,
    val signatureValid: Boolean,
    val chainLinkValid: Boolean,
    val calculatedHash: String,
    val storedHash: String,
    val failureReason: String? = null
)

data class DeviceTrustInfo(
    val keyAlias: String,
    val algorithm: String = "EC (secp256r1)",
    val digest: String = "SHA-256",
    val isInsideSecureHardware: Boolean,
    val keyAttestationStatus: String,
    val publicKeyFingerprint: String
)
