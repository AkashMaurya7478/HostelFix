package com.cse226.hostelfix.presentation.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cse226.hostelfix.data.model.Complaint
import com.cse226.hostelfix.data.model.ComplaintPriority
import com.cse226.hostelfix.data.model.ComplaintStatus
import com.cse226.hostelfix.data.repository.AdminRepositoryImpl
import com.cse226.hostelfix.domain.model.Resource
import com.cse226.hostelfix.domain.repository.AdminRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel managing administrator dashboard, filters, staff assignments, and status transitions.
 */
class AdminViewModel(
    private val adminRepository: AdminRepository = AdminRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    init {
        loadAllData()
    }

    fun loadAllData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            launch {
                adminRepository.getAllComplaints().collect { list ->
                    _uiState.update { it.copy(isLoading = false, complaints = list) }
                }
            }

            launch {
                adminRepository.getAllFeedback().collect { feedbackList ->
                    _uiState.update { it.copy(feedbackList = feedbackList) }
                }
            }
        }
    }

    fun setStatusFilter(status: ComplaintStatus?) {
        _uiState.update { it.copy(selectedStatusFilter = status) }
    }

    fun setCategoryFilter(category: String?) {
        _uiState.update { it.copy(selectedCategoryFilter = category) }
    }

    fun setPriorityFilter(priority: ComplaintPriority?) {
        _uiState.update { it.copy(selectedPriorityFilter = priority) }
    }

    fun setHostelFilter(hostel: String?) {
        _uiState.update { it.copy(selectedHostelFilter = hostel) }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun clearAllFilters() {
        _uiState.update {
            it.copy(
                selectedStatusFilter = null,
                selectedCategoryFilter = null,
                selectedPriorityFilter = null,
                selectedHostelFilter = null,
                searchQuery = ""
            )
        }
    }

    fun updateComplaintStatus(
        complaintId: String,
        studentId: String,
        newStatus: ComplaintStatus
    ) {
        viewModelScope.launch {
            adminRepository.updateComplaintStatus(complaintId, studentId, newStatus).collect { result ->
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

    fun assignDepartmentAndStaff(
        complaintId: String,
        studentId: String,
        department: String,
        staff: String,
        priority: ComplaintPriority
    ) {
        viewModelScope.launch {
            adminRepository.assignDepartmentAndStaff(complaintId, studentId, department, staff, priority).collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        _uiState.update { it.copy(isLoading = true) }
                    }
                    is Resource.Success -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                successMessage = "Complaint allocated to $department (Assigned: $staff)."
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
        return adminRepository.getComplaintById(complaintId)
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
