package com.example.echoproof.data.model

data class EvidenceCapsule(
    val id: String,
    val eventNumber: String, // e.g. "EP-001245"
    val eventType: EventType,
    val timestamp: Long,
    val confidenceScore: Int, // 0 to 100
    val evidenceStrength: Int, // 0 to 100
    val motionMagnitudeMax: Float,
    val gyroPeakRads: Float,
    val audioPeakDb: Float,
    val audioImpulseDetected: Boolean,
    val latitude: Double?,
    val longitude: Double?,
    val locationAccuracyMeters: Float?,
    val visualEvidenceUri: String?,
    val videoEvidenceUri: String? = null,
    val videoEvidenceHash: String? = null,
    val videoDurationSeconds: Long? = null,
    val audioEvidenceUri: String? = null,
    val audioEvidenceHash: String? = null,
    val audioDurationSeconds: Long? = null,
    val previousEventHash: String,
    val recordSha256Hash: String,
    val digitalSignatureBase64: String,
    val isHardwareBacked: Boolean,
    val verificationStatus: VerificationState,
    val syncStatus: SyncState,
    val waveformPoints: List<Float> = emptyList(),
    val timelineEvents: List<TimelineEvent> = emptyList()
)

enum class EventType(val title: String, val badgeColorHex: String) {
    IMPACT("IMPACT", "#FFB4AA"),
    FALL("FALL", "#FFD270"),
    SUDDEN_STOP("SUDDEN STOP", "#AAC7FF"),
    EMERGENCY("EMERGENCY", "#FFB4AB"),
    HIGH_DECIBEL_SHOCK("ACOUSTIC IMPULSE", "#FF5447")
}

enum class VerificationState {
    VERIFIED,
    TAMPER_DETECTED,
    PENDING_VERIFICATION
}

enum class SyncState {
    SYNCED,
    PENDING,
    OFFLINE_SAVED,
    FAILED
}

data class TimelineEvent(
    val timeFormatted: String,
    val description: String,
    val isCritical: Boolean = false,
    val confidenceNote: String? = null
)
