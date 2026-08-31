package com.example.echoproof.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.echoproof.data.model.EvidenceCapsule
import com.example.echoproof.data.repository.EvidenceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class VaultViewModel(private val evidenceRepository: EvidenceRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedFilter = MutableStateFlow("ALL")
    val selectedFilter: StateFlow<String> = _selectedFilter.asStateFlow()

    val filteredEvidence: StateFlow<List<EvidenceCapsule>> = combine(
        evidenceRepository.getAllEvidence(),
        _searchQuery,
        _selectedFilter
    ) { all, query, filter ->
        var list = all
        if (query.isNotBlank()) {
            list = list.filter {
                it.eventNumber.contains(query, ignoreCase = true) ||
                        it.recordSha256Hash.contains(query, ignoreCase = true) ||
                        it.eventType.name.contains(query, ignoreCase = true)
            }
        }
        when (filter) {
            "IMPACTS" -> list.filter { it.eventType.name == "IMPACT" }
            "FALLS" -> list.filter { it.eventType.name == "FALL" }
            "EMERGENCIES" -> list.filter { it.eventType.name == "EMERGENCY" }
            "VERIFIED" -> list.filter { it.verificationStatus.name == "VERIFIED" }
            else -> list
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setFilter(filter: String) {
        _selectedFilter.value = filter
    }

    fun deleteEvidence(id: String) {
        viewModelScope.launch {
            evidenceRepository.deleteEvidence(id)
        }
    }
}
