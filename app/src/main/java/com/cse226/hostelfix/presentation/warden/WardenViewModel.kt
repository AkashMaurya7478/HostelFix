package com.cse226.hostelfix.presentation.warden

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cse226.hostelfix.data.model.ChatMessage
import com.cse226.hostelfix.data.model.Complaint
import com.cse226.hostelfix.data.model.ComplaintPriority
import com.cse226.hostelfix.data.model.ComplaintStatus
import com.cse226.hostelfix.data.model.UserRole
import com.cse226.hostelfix.data.repository.ChatRepositoryImpl
import com.cse226.hostelfix.data.repository.WardenRepositoryImpl
import com.cse226.hostelfix.domain.model.Resource
import com.cse226.hostelfix.domain.repository.ChatRepository
import com.cse226.hostelfix.domain.repository.WardenRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel managing hostel block monitoring, warden status updates, departmental dispatch, and chat.
 */
class WardenViewModel(
    private val wardenRepository: WardenRepository = WardenRepositoryImpl(),
    private val chatRepository: ChatRepository = ChatRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(WardenUiState())
    val uiState: StateFlow<WardenUiState> = _uiState.asStateFlow()

    private var hostelJob: Job? = null

    fun initializeHostel(hostelName: String, isRefresh: Boolean = false) {
        val targetHostel = hostelName.ifBlank { "Aryabhatta Hostel" }
        hostelJob?.cancel()
        hostelJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    assignedHostel = targetHostel,
                    isLoading = !isRefresh && it.complaints.isEmpty(),
                    isRefreshing = isRefresh
                )
            }
            if (isRefresh) {
                delay(400)
            }
            wardenRepository.getComplaintsForHostel(targetHostel).collect { list ->
                _uiState.update { it.copy(isLoading = false, isRefreshing = false, complaints = list) }
            }
        }
    }

    fun refreshHostel() {
        initializeHostel(_uiState.value.assignedHostel, isRefresh = true)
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

    fun getChatMessagesStream(complaintId: String): Flow<List<ChatMessage>> {
        return chatRepository.getMessages(complaintId)
    }

    fun sendChatMessage(
        complaint: Complaint,
        senderId: String,
        senderName: String,
        message: String
    ) {
        if (message.isBlank()) return
        viewModelScope.launch {
            chatRepository.sendMessage(
                complaint = complaint,
                senderId = senderId,
                senderName = senderName,
                senderRole = UserRole.WARDEN.name,
                message = message
            ).collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        _uiState.update { it.copy(isSendingMessage = true, chatErrorMessage = null) }
                    }
                    is Resource.Success -> {
                        _uiState.update { it.copy(isSendingMessage = false, chatErrorMessage = null) }
                    }
                    is Resource.Error -> {
                        _uiState.update { it.copy(isSendingMessage = false, chatErrorMessage = result.message) }
                    }
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null, chatErrorMessage = null) }
    }
}
