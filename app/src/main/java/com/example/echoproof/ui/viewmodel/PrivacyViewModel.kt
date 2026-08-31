package com.example.echoproof.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.echoproof.audio.AudioPrivacyDetector
import com.example.echoproof.data.local.PreferencesManager
import com.example.echoproof.location.LocationTracker
import com.example.echoproof.sensor.SensorMonitorEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PrivacyCenterState(
    val rawAudioStored: Boolean = false,
    val continuousVideo: Boolean = false,
    val speechTranscription: Boolean = false,
    val onDeviceProcessing: Boolean = true,
    val locationSharingActive: Boolean = false,
    val audioAnalysisEnabled: Boolean = true,
    val cameraEvidenceEnabled: Boolean = true,
    val locationContextEnabled: Boolean = true
)

class PrivacyViewModel(
    private val prefs: PreferencesManager,
    private val locationTracker: LocationTracker,
    private val audioDetector: AudioPrivacyDetector,
    private val sensorEngine: SensorMonitorEngine
) : ViewModel() {

    private val _privacyState = MutableStateFlow(
        PrivacyCenterState(
            rawAudioStored = false,
            continuousVideo = false,
            speechTranscription = false,
            onDeviceProcessing = true,
            locationSharingActive = locationTracker.liveSession.value.isSharing,
            audioAnalysisEnabled = prefs.audioAnalysisEnabled,
            cameraEvidenceEnabled = prefs.cameraEvidenceEnabled,
            locationContextEnabled = prefs.locationContextEnabled
        )
    )
    val privacyState: StateFlow<PrivacyCenterState> = _privacyState.asStateFlow()

    fun toggleAudioAnalysis(enabled: Boolean) {
        prefs.audioAnalysisEnabled = enabled
        _privacyState.value = _privacyState.value.copy(audioAnalysisEnabled = enabled)
        
        if (prefs.isWitnessActive) {
            if (enabled) {
                audioDetector.startListening()
            } else {
                audioDetector.stopListening()
            }
        }
    }

    fun toggleCameraEvidence(enabled: Boolean) {
        prefs.cameraEvidenceEnabled = enabled
        _privacyState.value = _privacyState.value.copy(cameraEvidenceEnabled = enabled)
    }

    fun toggleLocationContext(enabled: Boolean) {
        prefs.locationContextEnabled = enabled
        _privacyState.value = _privacyState.value.copy(locationContextEnabled = enabled)
    }
}
