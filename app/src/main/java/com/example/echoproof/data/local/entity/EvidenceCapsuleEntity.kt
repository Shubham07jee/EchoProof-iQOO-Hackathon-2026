package com.example.echoproof.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.echoproof.data.model.EventType
import com.example.echoproof.data.model.EvidenceCapsule
import com.example.echoproof.data.model.SyncState
import com.example.echoproof.data.model.TimelineEvent
import com.example.echoproof.data.model.VerificationState
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

@Entity(tableName = "evidence_capsules")
data class EvidenceCapsuleEntity(
    @PrimaryKey
    val id: String,
    val eventNumber: String,
    val eventType: String,
    val timestamp: Long,
    val confidenceScore: Int,
    val evidenceStrength: Int,
    val motionMagnitudeMax: Float,
    val gyroPeakRads: Float,
    val audioPeakDb: Float,
    val audioImpulseDetected: Boolean,
    val latitude: Double?,
    val longitude: Double?,
    val locationAccuracyMeters: Float?,
    val visualEvidenceUri: String?,
    val videoEvidenceUri: String?,
    val videoEvidenceHash: String?,
    val videoDurationSeconds: Long?,
    val audioEvidenceUri: String?,
    val audioEvidenceHash: String?,
    val audioDurationSeconds: Long?,
    val previousEventHash: String,
    val recordSha256Hash: String,
    val digitalSignatureBase64: String,
    val isHardwareBacked: Boolean,
    val verificationStatus: String,
    val syncStatus: String,
    val waveformPointsJson: String,
    val timelineEventsJson: String
) {
    fun toDomainModel(): EvidenceCapsule {
        val gson = Gson()
        val waveformType = object : TypeToken<List<Float>>() {}.type
        val timelineType = object : TypeToken<List<TimelineEvent>>() {}.type
        val waveforms: List<Float> = try {
            gson.fromJson(waveformPointsJson, waveformType) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
        val timelines: List<TimelineEvent> = try {
            gson.fromJson(timelineEventsJson, timelineType) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }

        return EvidenceCapsule(
            id = id,
            eventNumber = eventNumber,
            eventType = try { EventType.valueOf(eventType) } catch (e: Exception) { EventType.IMPACT },
            timestamp = timestamp,
            confidenceScore = confidenceScore,
            evidenceStrength = evidenceStrength,
            motionMagnitudeMax = motionMagnitudeMax,
            gyroPeakRads = gyroPeakRads,
            audioPeakDb = audioPeakDb,
            audioImpulseDetected = audioImpulseDetected,
            latitude = latitude,
            longitude = longitude,
            locationAccuracyMeters = locationAccuracyMeters,
            visualEvidenceUri = visualEvidenceUri,
            videoEvidenceUri = videoEvidenceUri,
            videoEvidenceHash = videoEvidenceHash,
            videoDurationSeconds = videoDurationSeconds,
            audioEvidenceUri = audioEvidenceUri,
            audioEvidenceHash = audioEvidenceHash,
            audioDurationSeconds = audioDurationSeconds,
            previousEventHash = previousEventHash,
            recordSha256Hash = recordSha256Hash,
            digitalSignatureBase64 = digitalSignatureBase64,
            isHardwareBacked = isHardwareBacked,
            verificationStatus = try { VerificationState.valueOf(verificationStatus) } catch (e: Exception) { VerificationState.VERIFIED },
            syncStatus = try { SyncState.valueOf(syncStatus) } catch (e: Exception) { SyncState.OFFLINE_SAVED },
            waveformPoints = waveforms,
            timelineEvents = timelines
        )
    }

    companion object {
        fun fromDomainModel(capsule: EvidenceCapsule): EvidenceCapsuleEntity {
            val gson = Gson()
            return EvidenceCapsuleEntity(
                id = capsule.id,
                eventNumber = capsule.eventNumber,
                eventType = capsule.eventType.name,
                timestamp = capsule.timestamp,
                confidenceScore = capsule.confidenceScore,
                evidenceStrength = capsule.evidenceStrength,
                motionMagnitudeMax = capsule.motionMagnitudeMax,
                gyroPeakRads = capsule.gyroPeakRads,
                audioPeakDb = capsule.audioPeakDb,
                audioImpulseDetected = capsule.audioImpulseDetected,
                latitude = capsule.latitude,
                longitude = capsule.longitude,
                locationAccuracyMeters = capsule.locationAccuracyMeters,
                visualEvidenceUri = capsule.visualEvidenceUri,
                videoEvidenceUri = capsule.videoEvidenceUri,
                videoEvidenceHash = capsule.videoEvidenceHash,
                videoDurationSeconds = capsule.videoDurationSeconds,
                audioEvidenceUri = capsule.audioEvidenceUri,
                audioEvidenceHash = capsule.audioEvidenceHash,
                audioDurationSeconds = capsule.audioDurationSeconds,
                previousEventHash = capsule.previousEventHash,
                recordSha256Hash = capsule.recordSha256Hash,
                digitalSignatureBase64 = capsule.digitalSignatureBase64,
                isHardwareBacked = capsule.isHardwareBacked,
                verificationStatus = capsule.verificationStatus.name,
                syncStatus = capsule.syncStatus.name,
                waveformPointsJson = gson.toJson(capsule.waveformPoints),
                timelineEventsJson = gson.toJson(capsule.timelineEvents)
            )
        }
    }
}
