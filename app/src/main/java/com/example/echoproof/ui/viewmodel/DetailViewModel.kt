package com.example.echoproof.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.echoproof.data.model.EvidenceCapsule
import com.example.echoproof.data.model.VerificationResult
import com.example.echoproof.data.repository.EvidenceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DetailViewModel(private val evidenceRepository: EvidenceRepository) : ViewModel() {

    private val _capsule = MutableStateFlow<EvidenceCapsule?>(null)
    val capsule: StateFlow<EvidenceCapsule?> = _capsule.asStateFlow()

    private val _verificationResult = MutableStateFlow<VerificationResult?>(null)
    val verificationResult: StateFlow<VerificationResult?> = _verificationResult.asStateFlow()

    private val _isVerifying = MutableStateFlow(false)
    val isVerifying: StateFlow<Boolean> = _isVerifying.asStateFlow()

    fun loadEvidence(id: String) {
        viewModelScope.launch {
            evidenceRepository.getEvidenceById(id).collect { loaded ->
                _capsule.value = loaded
            }
        }
    }

    fun verifyCurrentCapsule() {
        val current = _capsule.value ?: return
        viewModelScope.launch {
            _isVerifying.value = true
            val result = evidenceRepository.verifyCapsule(current)
            _verificationResult.value = result
            _isVerifying.value = false
        }
    }
}
