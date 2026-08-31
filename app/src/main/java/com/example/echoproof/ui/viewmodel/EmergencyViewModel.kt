package com.example.echoproof.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.echoproof.data.model.EmergencyContact
import com.example.echoproof.data.repository.ActiveEmergencyState
import com.example.echoproof.data.repository.ContactRepository
import com.example.echoproof.data.repository.EmergencyRepository
import com.example.echoproof.location.LiveLocationSession
import com.example.echoproof.location.LocationTracker
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class EmergencyViewModel(
    private val emergencyRepository: EmergencyRepository,
    private val contactRepository: ContactRepository,
    private val locationTracker: LocationTracker
) : ViewModel() {

    val emergencyState: StateFlow<ActiveEmergencyState> = emergencyRepository.emergencyState
    val liveLocationSession: StateFlow<LiveLocationSession> = locationTracker.liveSession

    val contacts: StateFlow<List<EmergencyContact>> = contactRepository.getAllContacts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun dismissEmergency() {
        emergencyRepository.dismissEmergency()
        locationTracker.stopLiveSharing()
    }

    fun makeEmergencyCall() {
        emergencyRepository.makeEmergencyCall("911")
    }

    fun notifyEmergencyContact() {
        viewModelScope.launch {
            val primary = contactRepository.getPrimaryContact()
            emergencyRepository.notifyEmergencyContact(primary?.phone ?: "+1 (555) 019-2834")
        }
    }

    fun toggleLocationSharing() {
        if (liveLocationSession.value.isSharing) {
            locationTracker.stopLiveSharing()
        } else {
            locationTracker.startLiveSharing("Emergency Contact")
        }
    }
}
