package com.example.echoproof

import android.app.Application
import com.example.echoproof.audio.AudioPrivacyDetector
import com.example.echoproof.camera.CameraEvidenceManager
import com.example.echoproof.data.local.AppDatabase
import com.example.echoproof.data.local.PreferencesManager
import com.example.echoproof.data.repository.AuthRepository
import com.example.echoproof.data.repository.ContactRepository
import com.example.echoproof.data.repository.EmergencyRepository
import com.example.echoproof.data.repository.EvidenceRepository
import com.example.echoproof.data.repository.SyncRepository
import com.example.echoproof.location.LocationTracker
import com.example.echoproof.sensor.SensorMonitorEngine

class EchoProofApplication : Application() {

    lateinit var preferencesManager: PreferencesManager
        private set

    lateinit var database: AppDatabase
        private set

    lateinit var sensorEngine: SensorMonitorEngine
        private set

    lateinit var audioDetector: AudioPrivacyDetector
        private set

    lateinit var cameraEvidenceManager: CameraEvidenceManager
        private set

    lateinit var locationTracker: LocationTracker
        private set

    lateinit var evidenceRepository: EvidenceRepository
        private set

    lateinit var contactRepository: ContactRepository
        private set

    lateinit var authRepository: AuthRepository
        private set

    lateinit var syncRepository: SyncRepository
        private set

    lateinit var emergencyRepository: EmergencyRepository
        private set

    override fun onCreate() {
        super.onCreate()

        preferencesManager = PreferencesManager(this)
        database = AppDatabase.getInstance(this)

        sensorEngine = SensorMonitorEngine(this)
        audioDetector = AudioPrivacyDetector(this)
        cameraEvidenceManager = CameraEvidenceManager(this)
        locationTracker = LocationTracker(this)

        evidenceRepository = EvidenceRepository(database.evidenceDao())
        contactRepository = ContactRepository(database.contactDao())
        authRepository = AuthRepository(preferencesManager)
        syncRepository = SyncRepository(this, database.evidenceDao())
        emergencyRepository = EmergencyRepository(this)
    }
}
