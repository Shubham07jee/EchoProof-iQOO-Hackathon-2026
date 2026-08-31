package com.example.echoproof.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.echoproof.crypto.CryptoEngine
import com.example.echoproof.data.local.dao.ContactDao
import com.example.echoproof.data.local.dao.EvidenceDao
import com.example.echoproof.data.local.entity.EmergencyContactEntity
import com.example.echoproof.data.local.entity.EvidenceCapsuleEntity
import com.example.echoproof.data.model.EventType
import com.example.echoproof.data.model.EvidenceCapsule
import com.example.echoproof.data.model.SyncState
import com.example.echoproof.data.model.TimelineEvent
import com.example.echoproof.data.model.VerificationState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

import androidx.room.migration.Migration

@Database(
    entities = [EvidenceCapsuleEntity::class, EmergencyContactEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun evidenceDao(): EvidenceDao
    abstract fun contactDao(): ContactDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE evidence_capsules ADD COLUMN videoEvidenceUri TEXT")
                db.execSQL("ALTER TABLE evidence_capsules ADD COLUMN videoEvidenceHash TEXT")
                db.execSQL("ALTER TABLE evidence_capsules ADD COLUMN videoDurationSeconds INTEGER")
                db.execSQL("ALTER TABLE evidence_capsules ADD COLUMN audioEvidenceUri TEXT")
                db.execSQL("ALTER TABLE evidence_capsules ADD COLUMN audioEvidenceHash TEXT")
                db.execSQL("ALTER TABLE evidence_capsules ADD COLUMN audioDurationSeconds INTEGER")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "echoproof_secure.db"
                ).addMigrations(MIGRATION_1_2)
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        // Seed initial verified mock incidents matching design mockups (EP-001245 & EP-001242)
                        CoroutineScope(Dispatchers.IO).launch {
                            val database = getInstance(context)
                            seedInitialData(database)
                        }
                    }
                }).build()
                INSTANCE = instance
                instance
            }
        }

        private suspend fun seedInitialData(db: AppDatabase) {
            val contactDao = db.contactDao()
            val evidenceDao = db.evidenceDao()

            // Seed default emergency contact
            contactDao.insertContact(
                EmergencyContactEntity(
                    id = 1,
                    name = "Sarah Jenkins",
                    phone = "+1 (555) 019-2834",
                    relationship = "Spouse",
                    isPrimary = true,
                    notifyOnEmergency = true,
                    shareLocationOnEmergency = true
                )
            )

            // Seed Mock Event EP-001242
            val event42Timestamp = 1757002500000L // 04 Sep 2026 14:15 UTC
            val payload42 = CryptoEngine.createCanonicalPayload(
                eventNumber = "EP-001242",
                eventType = EventType.SUDDEN_STOP.name,
                timestamp = event42Timestamp,
                confidence = 88,
                maxMotion = 18.4f,
                audioPeakDb = 72.0f,
                lat = 37.7749,
                lng = -122.4194,
                prevHash = "0x0000000000000000000000000000000000000000000000000000000000000000"
            )
            val hash42 = CryptoEngine.calculateSha256(payload42)
            val sig42 = CryptoEngine.signData(payload42.toByteArray(Charsets.UTF_8))

            val capsule42 = EvidenceCapsule(
                id = "ep-001242-uuid",
                eventNumber = "EP-001242",
                eventType = EventType.SUDDEN_STOP,
                timestamp = event42Timestamp,
                confidenceScore = 88,
                evidenceStrength = 84,
                motionMagnitudeMax = 18.4f,
                gyroPeakRads = 4.2f,
                audioPeakDb = 72.0f,
                audioImpulseDetected = true,
                latitude = 37.7749,
                longitude = -122.4194,
                locationAccuracyMeters = 5.2f,
                visualEvidenceUri = null,
                previousEventHash = "0x0000000000000000000000000000000000000000000000000000000000000000",
                recordSha256Hash = hash42,
                digitalSignatureBase64 = sig42,
                isHardwareBacked = true,
                verificationStatus = VerificationState.VERIFIED,
                syncStatus = SyncState.SYNCED,
                waveformPoints = listOf(0.1f, 0.12f, 0.1f, 0.35f, 0.1f, 0.55f, 0.95f, 0.2f, 0.1f, 0.12f),
                timelineEvents = listOf(
                    TimelineEvent("14:14:50", "Witness Mode Active"),
                    TimelineEvent("14:15:00", "Sudden Deceleration Spike", isCritical = true, confidenceNote = "88% Confidence"),
                    TimelineEvent("14:15:01", "Evidence Capsule Sealed"),
                    TimelineEvent("14:15:02", "Digital Signature Applied")
                )
            )
            evidenceDao.insertEvidence(EvidenceCapsuleEntity.fromDomainModel(capsule42))

            // Seed Mock Event EP-001245 (matches Image 11 & Image 12 exactly)
            val event45Timestamp = 1757097737000L // 05 Sep 2026 18:42:17 UTC
            val payload45 = CryptoEngine.createCanonicalPayload(
                eventNumber = "EP-001245",
                eventType = EventType.IMPACT.name,
                timestamp = event45Timestamp,
                confidence = 93,
                maxMotion = 28.6f,
                audioPeakDb = 89.4f,
                lat = 37.7833,
                lng = -122.4167,
                prevHash = hash42
            )
            val hash45 = CryptoEngine.calculateSha256(payload45)
            val sig45 = CryptoEngine.signData(payload45.toByteArray(Charsets.UTF_8))

            val capsule45 = EvidenceCapsule(
                id = "ep-001245-uuid",
                eventNumber = "EP-001245",
                eventType = EventType.IMPACT,
                timestamp = event45Timestamp,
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
                previousEventHash = hash42,
                recordSha256Hash = hash45,
                digitalSignatureBase64 = sig45,
                isHardwareBacked = true,
                verificationStatus = VerificationState.VERIFIED,
                syncStatus = SyncState.SYNCED,
                waveformPoints = listOf(0.1f, 0.15f, 0.85f, 0.2f, 0.65f, 0.98f, 0.4f, 0.1f, 0.12f),
                timelineEvents = listOf(
                    TimelineEvent("18:30:00", "Witness Mode Active"),
                    TimelineEvent("18:42:15", "Unusual Motion Detected"),
                    TimelineEvent("18:42:17", "Impact Detected", isCritical = true, confidenceNote = "93% Confidence"),
                    TimelineEvent("18:42:18", "Evidence Capsule Created"),
                    TimelineEvent("18:42:19", "Digital Signature Applied"),
                    TimelineEvent("18:42:20", "Verified & Secured")
                )
            )
            evidenceDao.insertEvidence(EvidenceCapsuleEntity.fromDomainModel(capsule45))
        }
    }
}
