package com.example.echoproof.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.echoproof.data.local.PreferencesManager
import com.example.echoproof.data.model.EvidenceCapsule
import com.example.echoproof.data.model.LiveSensorState
import com.example.echoproof.data.repository.EmergencyRepository
import com.example.echoproof.data.repository.EvidenceRepository
import com.example.echoproof.data.repository.SyncRepository
import com.example.echoproof.location.LocationTracker
import com.example.echoproof.sensor.SensorMonitorEngine
import com.example.echoproof.service.WitnessForegroundService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(
    private val context: Context,
    private val sensorEngine: SensorMonitorEngine,
    private val audioDetector: com.example.echoproof.audio.AudioPrivacyDetector,
    private val cameraEvidenceManager: com.example.echoproof.camera.CameraEvidenceManager,
    private val locationTracker: LocationTracker,
    private val evidenceRepository: EvidenceRepository,
    private val emergencyRepository: EmergencyRepository,
    private val syncRepository: SyncRepository,
    private val prefs: PreferencesManager
) : ViewModel() {

    val liveSensorState: StateFlow<LiveSensorState> = sensorEngine.sensorState

    val latestEvidence: StateFlow<EvidenceCapsule?> = evidenceRepository.getLatestEvidence()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _isWitnessActive = MutableStateFlow(prefs.isWitnessActive)
    val isWitnessActive: StateFlow<Boolean> = _isWitnessActive.asStateFlow()

    init {
        if (prefs.isWitnessActive) {
            startWitnessMode()
        }

        // Listen for sensor incident events
        viewModelScope.launch {
            sensorEngine.incidentEvents.collect { detection ->
                if (detection.isImpactDetected) {
                    handleIncidentDetected(detection)
                }
            }
        }
        
        // Listen for audio shock events and feed back to sensorEngine
        viewModelScope.launch {
            audioDetector.isImpulseShockDetected.collect { isShock ->
                if (isShock) {
                    sensorEngine.setAudioShockDetected(true)
                }
            }
        }
    }

    fun toggleWitnessMode() {
        val newState = !_isWitnessActive.value
        _isWitnessActive.value = newState
        prefs.isWitnessActive = newState

        if (newState) {
            startWitnessMode()
        } else {
            stopWitnessMode()
        }
    }

    private fun startWitnessMode() {
        sensorEngine.startMonitoring()
        if (prefs.audioAnalysisEnabled) {
            audioDetector.startListening()
        }
        WitnessForegroundService.startService(context)
    }

    private fun stopWitnessMode() {
        sensorEngine.stopMonitoring()
        audioDetector.stopListening()
        WitnessForegroundService.stopService(context)
    }

    private suspend fun handleIncidentDetected(detection: com.example.echoproof.sensor.DetectionResult) {
        Log.d("EchoProof", "[EchoProof] Evidence Mode activated (Triggered by ${detection.eventType})")

        // 1. Real Location Acquisition (Zero fake fallback coordinates)
        val location = locationTracker.getLatestLocation()

        // 2. Camera Evidence Capture (Photo Snapshot + Video Stream)
        val photoUri: String?
        val videoResult: com.example.echoproof.camera.VideoEvidenceResult?
        if (prefs.cameraEvidenceEnabled) {
            photoUri = cameraEvidenceManager.captureEvidenceSnapshot()
            videoResult = cameraEvidenceManager.recordEvidenceVideo(3)
        } else {
            Log.d("EchoProof", "[EchoProof] Camera evidence skipped (Disabled in settings)")
            photoUri = null
            videoResult = null
        }

        // 3. Optional Authorized Audio Capture (Privacy-First)
        Log.d("EchoProof", "[EchoProof] Audio evidence enabled = ${prefs.saveAudioEvidenceEnabled.toString().uppercase()}")
        val audioResult = if (prefs.saveAudioEvidenceEnabled) {
            audioDetector.recordEvidenceAudio(3)
        } else {
            Log.d("EchoProof", "[EchoProof] Audio evidence skipped (Disabled in privacy settings)")
            null
        }

        // 4. Cryptographic Evidence Capsule Creation & Signing
        if (location != null) {
            Log.d("EchoProof", "[EchoProof] Location saved to evidence (lat=${location.latitude}, lon=${location.longitude}, accuracy=±${location.accuracy}m)")
        } else {
            Log.d("EchoProof", "[EchoProof] Location saved to evidence (Location UNAVAILABLE)")
        }

        val capsule = evidenceRepository.createAndStoreEvidenceCapsule(
            detection = detection,
            lat = location?.latitude,
            lng = location?.longitude,
            accuracy = location?.accuracy,
            audioPeakDb = audioDetector.currentDbLevel.value,
            photoUri = photoUri,
            waveform = liveSensorState.value.recentWaveform,
            videoUri = videoResult?.filePath,
            videoHash = videoResult?.sha256Hash,
            videoDuration = videoResult?.durationSeconds,
            audioUri = audioResult?.filePath,
            audioHash = audioResult?.sha256Hash,
            audioDuration = audioResult?.durationSeconds
        )

        Log.d("EchoProof", "[EchoProof] Evidence Capsule created: ${capsule.eventNumber}")
        Log.d("EchoProof", "[EchoProof] SHA-256 generated: ${capsule.recordSha256Hash}")
        Log.d("EchoProof", "[EchoProof] Digital signature generated: ${capsule.digitalSignatureBase64}")

        // 5. Automatic Firebase Cloud Sync when enabled
        if (prefs.cloudSyncEnabled) {
            viewModelScope.launch {
                Log.d("EchoProof", "[EchoProof] Triggering Firebase cloud synchronization...")
                val success = syncRepository.triggerManualSync()
                if (success) {
                    Log.d("EchoProof", "[EchoProof] Firebase sync successful: ${capsule.eventNumber}")
                } else {
                    Log.d("EchoProof", "[EchoProof] Firebase sync queued (Offline / Pending upload)")
                }
            }
        } else {
            Log.d("EchoProof", "[EchoProof] Cloud sync disabled • Record stored securely in offline vault")
        }

        // 6. Trigger Emergency Alert System
        emergencyRepository.triggerEmergency(capsule)
    }

    fun simulateIncident() {
        sensorEngine.simulateIncident("IMPACT")
    }
}
