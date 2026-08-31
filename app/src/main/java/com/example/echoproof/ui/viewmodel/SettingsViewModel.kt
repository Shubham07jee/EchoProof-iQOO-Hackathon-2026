package com.example.echoproof.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.echoproof.crypto.CryptoEngine
import com.example.echoproof.data.local.PreferencesManager
import com.example.echoproof.data.model.DeviceTrustInfo
import com.example.echoproof.data.model.EmergencyContact
import com.example.echoproof.data.repository.ContactRepository
import com.example.echoproof.data.repository.EvidenceRepository
import com.example.echoproof.data.repository.SyncRepository
import com.example.echoproof.data.repository.SyncStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val prefs: PreferencesManager,
    private val contactRepository: ContactRepository,
    private val evidenceRepository: EvidenceRepository,
    private val syncRepository: SyncRepository
) : ViewModel() {

    private val _sensitivity = MutableStateFlow(prefs.sensitivity)
    val sensitivity: StateFlow<String> = _sensitivity.asStateFlow()

    private val _cloudSyncEnabled = MutableStateFlow(prefs.cloudSyncEnabled)
    val cloudSyncEnabled: StateFlow<Boolean> = _cloudSyncEnabled.asStateFlow()

    private val _saveAudioEvidenceEnabled = MutableStateFlow(prefs.saveAudioEvidenceEnabled)
    val saveAudioEvidenceEnabled: StateFlow<Boolean> = _saveAudioEvidenceEnabled.asStateFlow()

    private val _biometricEnabled = MutableStateFlow(prefs.biometricLockEnabled)
    val biometricEnabled: StateFlow<Boolean> = _biometricEnabled.asStateFlow()

    val contacts: StateFlow<List<EmergencyContact>> = contactRepository.getAllContacts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val syncStatus: StateFlow<SyncStatus> = syncRepository.syncStatus

    val deviceTrustInfo: DeviceTrustInfo = CryptoEngine.getDeviceTrustInfo()

    fun updateSensitivity(value: String) {
        prefs.sensitivity = value
        _sensitivity.value = value
    }

    fun toggleCloudSync(enabled: Boolean) {
        prefs.cloudSyncEnabled = enabled
        _cloudSyncEnabled.value = enabled
    }

    fun toggleSaveAudioEvidence(enabled: Boolean) {
        prefs.saveAudioEvidenceEnabled = enabled
        _saveAudioEvidenceEnabled.value = enabled
    }

    fun toggleBiometric(enabled: Boolean) {
        prefs.biometricLockEnabled = enabled
        _biometricEnabled.value = enabled
    }

    fun addContact(name: String, phone: String, relationship: String) {
        viewModelScope.launch {
            contactRepository.saveContact(
                EmergencyContact(
                    name = name,
                    phone = phone,
                    relationship = relationship,
                    isPrimary = contacts.value.isEmpty()
                )
            )
        }
    }

    fun deleteContact(contact: EmergencyContact) {
        viewModelScope.launch {
            contactRepository.deleteContact(contact)
        }
    }

    fun clearLocalEvidence() {
        viewModelScope.launch {
            evidenceRepository.clearAll()
        }
    }

    fun triggerManualSync() {
        viewModelScope.launch {
            syncRepository.triggerManualSync()
        }
    }
}
