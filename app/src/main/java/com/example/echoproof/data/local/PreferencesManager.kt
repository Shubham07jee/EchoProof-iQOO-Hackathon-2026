package com.example.echoproof.data.local

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("echoproof_prefs", Context.MODE_PRIVATE)

    private val _isWitnessActiveFlow = MutableStateFlow(isWitnessActive)
    val isWitnessActiveFlow: StateFlow<Boolean> = _isWitnessActiveFlow.asStateFlow()

    var isOnboardingCompleted: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDING_COMPLETED, false)
        set(value) = prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETED, value).apply()

    var isWitnessActive: Boolean
        get() = prefs.getBoolean(KEY_WITNESS_ACTIVE, false)
        set(value) {
            prefs.edit().putBoolean(KEY_WITNESS_ACTIVE, value).apply()
            _isWitnessActiveFlow.value = value
        }

    var sensitivity: String // "LOW", "MEDIUM", "HIGH"
        get() = prefs.getString(KEY_SENSITIVITY, "MEDIUM") ?: "MEDIUM"
        set(value) = prefs.edit().putString(KEY_SENSITIVITY, value).apply()

    var audioAnalysisEnabled: Boolean
        get() = prefs.getBoolean(KEY_AUDIO_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_AUDIO_ENABLED, value).apply()

    var saveAudioEvidenceEnabled: Boolean
        get() = prefs.getBoolean(KEY_SAVE_AUDIO_EVIDENCE, false)
        set(value) = prefs.edit().putBoolean(KEY_SAVE_AUDIO_EVIDENCE, value).apply()

    var cameraEvidenceEnabled: Boolean
        get() = prefs.getBoolean(KEY_CAMERA_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_CAMERA_ENABLED, value).apply()

    var locationContextEnabled: Boolean
        get() = prefs.getBoolean(KEY_LOCATION_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_LOCATION_ENABLED, value).apply()

    var cloudSyncEnabled: Boolean
        get() = prefs.getBoolean(KEY_CLOUD_SYNC_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_CLOUD_SYNC_ENABLED, value).apply()

    var biometricLockEnabled: Boolean
        get() = prefs.getBoolean(KEY_BIOMETRIC_ENABLED, false)
        set(value) = prefs.edit().putBoolean(KEY_BIOMETRIC_ENABLED, value).apply()

    var userEmail: String?
        get() = prefs.getString(KEY_USER_EMAIL, "user@echoproof.security")
        set(value) = prefs.edit().putString(KEY_USER_EMAIL, value).apply()

    var userName: String?
        get() = prefs.getString(KEY_USER_NAME, "EchoProof Agent")
        set(value) = prefs.edit().putString(KEY_USER_NAME, value).apply()

    var firebaseUid: String?
        get() = prefs.getString(KEY_FIREBASE_UID, null)
        set(value) = prefs.edit().putString(KEY_FIREBASE_UID, value).apply()

    var liveLocationDurationMinutes: Int
        get() = prefs.getInt(KEY_LIVE_LOC_DURATION, 15)
        set(value) = prefs.edit().putInt(KEY_LIVE_LOC_DURATION, value).apply()

    companion object {
        private const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
        private const val KEY_WITNESS_ACTIVE = "witness_active"
        private const val KEY_SENSITIVITY = "sensitivity"
        private const val KEY_AUDIO_ENABLED = "audio_enabled"
        private const val KEY_SAVE_AUDIO_EVIDENCE = "save_audio_evidence"
        private const val KEY_CAMERA_ENABLED = "camera_enabled"
        private const val KEY_LOCATION_ENABLED = "location_enabled"
        private const val KEY_CLOUD_SYNC_ENABLED = "cloud_sync_enabled"
        private const val KEY_BIOMETRIC_ENABLED = "biometric_enabled"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_FIREBASE_UID = "firebase_uid"
        private const val KEY_LIVE_LOC_DURATION = "live_location_duration"
    }
}
