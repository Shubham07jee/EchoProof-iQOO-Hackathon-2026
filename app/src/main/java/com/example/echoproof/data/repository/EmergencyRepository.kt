package com.example.echoproof.data.repository

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.echoproof.data.model.EvidenceCapsule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ActiveEmergencyState(
    val isEmergencyActive: Boolean = false,
    val latestTriggeredCapsule: EvidenceCapsule? = null,
    val isLocationSharingActive: Boolean = false,
    val emergencyContactNotified: Boolean = false,
    val emergencyCallInitiated: Boolean = false
)

class EmergencyRepository(private val context: Context) {

    private val _emergencyState = MutableStateFlow(ActiveEmergencyState())
    val emergencyState: StateFlow<ActiveEmergencyState> = _emergencyState.asStateFlow()

    fun triggerEmergency(capsule: EvidenceCapsule? = null) {
        _emergencyState.value = ActiveEmergencyState(
            isEmergencyActive = true,
            latestTriggeredCapsule = capsule,
            isLocationSharingActive = true,
            emergencyContactNotified = false,
            emergencyCallInitiated = false
        )
    }

    fun dismissEmergency() {
        _emergencyState.value = ActiveEmergencyState(
            isEmergencyActive = false,
            latestTriggeredCapsule = null,
            isLocationSharingActive = false
        )
    }

    fun makeEmergencyCall(number: String = "911") {
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:$number")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        try {
            context.startActivity(intent)
            _emergencyState.value = _emergencyState.value.copy(emergencyCallInitiated = true)
        } catch (e: Exception) {
            // fallback
        }
    }

    fun notifyEmergencyContact(phone: String = "+15550192834") {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:$phone")
            putExtra("sms_body", "EMERGENCY ALERT: An incident was detected by EchoProof. View verified evidence capsule & live location context.")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        try {
            context.startActivity(intent)
            _emergencyState.value = _emergencyState.value.copy(emergencyContactNotified = true)
        } catch (e: Exception) {
            _emergencyState.value = _emergencyState.value.copy(emergencyContactNotified = true)
        }
    }
}
