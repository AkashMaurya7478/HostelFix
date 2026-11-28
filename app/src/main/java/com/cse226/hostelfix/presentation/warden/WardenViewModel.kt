package com.cse226.hostelfix.presentation.warden

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cse226.hostelfix.data.model.Complaint
import com.cse226.hostelfix.data.model.ComplaintPriority
import com.cse226.hostelfix.data.model.ComplaintStatus
import com.cse226.hostelfix.data.repository.WardenRepositoryImpl
import com.cse226.hostelfix.domain.model.Resource
import com.cse226.hostelfix.domain.repository.WardenRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel managing hostel block monitoring, warden status updates, and departmental dispatch.
 */
class WardenViewModel(
    private val wardenRepository: WardenRepository = WardenRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(WardenUiState())
    val uiState: StateFlow<WardenUiState> = _uiState.asStateFlow()

    fun initializeHostel(hostelName: String) {
        val targetHostel = hostelName.ifBlank { "Aryabhatta Hostel" }
        _uiState.update { it.copy(assignedHostel = targetHostel, isLoading = true) }

        viewModelScope.launch {
            wardenRepository.getComplaintsForHostel(targetHostel).collect { list ->
                _uiState.update { it.copy(isLoading = false, complaints = list) }
            }
        }
    }

    fun setBlockFilter(block: String?) {
        _uiState.update { it.copy(selectedBlockFilter = block) }
    }

    fun setStatusFilter(status: ComplaintStatus?) {
        _uiState.update { it.copy(selectedStatusFilter = status) }
    }

    fun setPriorityFilter(priority: ComplaintPriority?) {
        _uiState.update { it.copy(selectedPriorityFilter = priority) }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun clearFilters() {
        _uiState.update {
            it.copy(
                selectedBlockFilter = null,
                selectedStatusFilter = null,
                selectedPriorityFilter = null,
                searchQuery = ""
            )
        }
    }

    fun updateStatus(complaintId: String, studentId: String, newStatus: ComplaintStatus) {
        viewModelScope.launch {
            wardenRepository.updateComplaintStatus(complaintId, studentId, newStatus).collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        _uiState.update { it.copy(isLoading = true) }
                    }
                    is Resource.Success -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                successMessage = "Complaint status updated to ${newStatus.displayName}."
                            )
                        }
                    }
                    is Resource.Error -> {
                        _uiState.update {
                            it.copy(isLoading = false, errorMessage = result.message)
                        }
                    }
                }
            }
        }
    }

    fun assignStaff(
        complaintId: String,
        studentId: String,
        department: String,
        staff: String,
        priority: ComplaintPriority
    ) {
        viewModelScope.launch {
            wardenRepository.assignStaff(complaintId, studentId, department, staff, priority).collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        _uiState.update { it.copy(isLoading = true) }
                    }
                    is Resource.Success -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                successMessage = "Staff assigned to complaint #${complaintId}."
                            )
                        }
                    }
                    is Resource.Error -> {
                        _uiState.update {
                            it.copy(isLoading = false, errorMessage = result.message)
                        }
                    }
                }
            }
        }
    }

    fun getComplaintStream(complaintId: String): Flow<Complaint?> {
        return wardenRepository.getComplaintById(complaintId)
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
