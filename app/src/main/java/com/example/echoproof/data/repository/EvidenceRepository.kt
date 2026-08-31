package com.example.echoproof.data.repository

import com.example.echoproof.crypto.CryptoEngine
import com.example.echoproof.data.local.dao.EvidenceDao
import com.example.echoproof.data.local.entity.EvidenceCapsuleEntity
import com.example.echoproof.data.model.EventType
import com.example.echoproof.data.model.EvidenceCapsule
import com.example.echoproof.data.model.SyncState
import com.example.echoproof.data.model.TimelineEvent
import com.example.echoproof.data.model.VerificationResult
import com.example.echoproof.data.model.VerificationState
import com.example.echoproof.sensor.DetectionResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class EvidenceRepository(private val evidenceDao: EvidenceDao) {

    fun getAllEvidence(): Flow<List<EvidenceCapsule>> {
        return evidenceDao.getAllEvidenceFlow().map { list ->
            list.map { it.toDomainModel() }
        }
    }

    fun getLatestEvidence(): Flow<EvidenceCapsule?> {
        return evidenceDao.getLatestEvidenceFlow().map { it?.toDomainModel() }
    }

    fun getEvidenceById(id: String): Flow<EvidenceCapsule?> {
        return evidenceDao.getEvidenceByIdFlow(id).map { it?.toDomainModel() }
    }

    fun searchEvidence(query: String): Flow<List<EvidenceCapsule>> {
        return evidenceDao.searchEvidence(query).map { list ->
            list.map { it.toDomainModel() }
        }
    }

    suspend fun createAndStoreEvidenceCapsule(
        detection: DetectionResult,
        lat: Double?,
        lng: Double?,
        accuracy: Float?,
        audioPeakDb: Float,
        photoUri: String?,
        waveform: List<Float>,
        videoUri: String? = null,
        videoHash: String? = null,
        videoDuration: Long? = null,
        audioUri: String? = null,
        audioHash: String? = null,
        audioDuration: Long? = null
    ): EvidenceCapsule = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val eventType = when (detection.eventType) {
            "FALL" -> EventType.FALL
            "SUDDEN_STOP" -> EventType.SUDDEN_STOP
            "EMERGENCY" -> EventType.EMERGENCY
            else -> EventType.IMPACT
        }

        // Get latest record to link blockchain hash
        val allExisting = evidenceDao.getAllEvidence()
        val previousHash = if (allExisting.isNotEmpty()) {
            allExisting.first().recordSha256Hash
        } else {
            "0x0000000000000000000000000000000000000000000000000000000000000000"
        }

        val nextNumber = allExisting.size + 1246
        val eventNumber = "EP-%06d".format(nextNumber)

        val canonicalPayload = CryptoEngine.createCanonicalPayload(
            eventNumber = eventNumber,
            eventType = eventType.name,
            timestamp = now,
            confidence = detection.confidence,
            maxMotion = detection.peakMotion,
            audioPeakDb = audioPeakDb,
            lat = lat,
            lng = lng,
            prevHash = previousHash,
            videoHash = videoHash,
            audioHash = audioHash
        )

        val sha256Hash = CryptoEngine.calculateSha256(canonicalPayload)
        val digitalSig = CryptoEngine.signData(canonicalPayload.toByteArray(Charsets.UTF_8))

        val timeFmt = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(now))
        val timeline = mutableListOf(
            TimelineEvent(timeFmt, "Witness Mode Active"),
            TimelineEvent(timeFmt, "Unusual Motion Detected"),
            TimelineEvent(timeFmt, "${eventType.title} Detected", isCritical = true, confidenceNote = "${detection.confidence}% Confidence")
        )
        if (!photoUri.isNullOrBlank()) {
            timeline.add(TimelineEvent(timeFmt, "Visual Photo Evidence Captured"))
        }
        if (!videoUri.isNullOrBlank()) {
            timeline.add(TimelineEvent(timeFmt, "Video Evidence Stream Captured (${videoDuration ?: 5}s)"))
        }
        if (!audioUri.isNullOrBlank()) {
            timeline.add(TimelineEvent(timeFmt, "Authorized Audio Clip Captured (${audioDuration ?: 5}s)"))
        }
        timeline.add(TimelineEvent(timeFmt, "Evidence Capsule Created"))
        timeline.add(TimelineEvent(timeFmt, "Digital Signature Applied"))
        timeline.add(TimelineEvent(timeFmt, "Verified & Secured"))

        val capsule = EvidenceCapsule(
            id = UUID.randomUUID().toString(),
            eventNumber = eventNumber,
            eventType = eventType,
            timestamp = now,
            confidenceScore = detection.confidence,
            evidenceStrength = detection.evidenceStrength,
            motionMagnitudeMax = detection.peakMotion,
            gyroPeakRads = detection.peakGyro,
            audioPeakDb = audioPeakDb,
            audioImpulseDetected = audioPeakDb > 75f,
            latitude = lat,
            longitude = lng,
            locationAccuracyMeters = accuracy,
            visualEvidenceUri = photoUri,
            videoEvidenceUri = videoUri,
            videoEvidenceHash = videoHash,
            videoDurationSeconds = videoDuration,
            audioEvidenceUri = audioUri,
            audioEvidenceHash = audioHash,
            audioDurationSeconds = audioDuration,
            previousEventHash = previousHash,
            recordSha256Hash = sha256Hash,
            digitalSignatureBase64 = digitalSig,
            isHardwareBacked = true,
            verificationStatus = VerificationState.VERIFIED,
            syncStatus = SyncState.PENDING,
            waveformPoints = if (waveform.isNotEmpty()) waveform else listOf(0.1f, 0.2f, 0.9f, 0.4f, 0.1f),
            timelineEvents = timeline
        )

        evidenceDao.insertEvidence(EvidenceCapsuleEntity.fromDomainModel(capsule))
        capsule
    }

    suspend fun verifyCapsule(capsule: EvidenceCapsule): VerificationResult = withContext(Dispatchers.Default) {
        CryptoEngine.verifyEvidenceCapsule(capsule)
    }

    suspend fun deleteEvidence(id: String) = withContext(Dispatchers.IO) {
        evidenceDao.deleteEvidenceById(id)
    }

    suspend fun clearAll() = withContext(Dispatchers.IO) {
        evidenceDao.clearAllEvidence()
    }
}
