package com.cse226.hostelfix.presentation.student

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cse226.hostelfix.data.model.ChatMessage
import com.cse226.hostelfix.data.model.Complaint
import com.cse226.hostelfix.data.model.ComplaintStatus
import com.cse226.hostelfix.data.model.User
import com.cse226.hostelfix.data.model.UserRole
import com.cse226.hostelfix.data.repository.ChatRepositoryImpl
import com.cse226.hostelfix.data.repository.ComplaintRepositoryImpl
import com.cse226.hostelfix.domain.model.Resource
import com.cse226.hostelfix.domain.repository.ChatRepository
import com.cse226.hostelfix.domain.repository.ComplaintRepository
import com.cse226.hostelfix.domain.usecase.AnalyzeComplaintWithGeminiUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel managing Student operations: complaint lists, submission, tracking, feedback,
 * chat communication, deletion, and Gemini AI complaint analysis.
 */
class StudentViewModel(
    private val complaintRepository: ComplaintRepository = ComplaintRepositoryImpl(),
    private val chatRepository: ChatRepository = ChatRepositoryImpl(),
    private val analyzeWithGeminiUseCase: AnalyzeComplaintWithGeminiUseCase = AnalyzeComplaintWithGeminiUseCase()
) : ViewModel() {

    private val _uiState = MutableStateFlow(StudentUiState())
    val uiState: StateFlow<StudentUiState> = _uiState.asStateFlow()

    private var currentStudentId: String = ""
    private var complaintsJob: Job? = null

    init {
        // Auto-load on startup if user is authenticated in Firebase Auth
        val initialUid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
        if (!initialUid.isNullOrBlank()) {
            loadStudentComplaints(initialUid)
        }
    }

    fun loadStudentComplaints(studentId: String = "", isRefresh: Boolean = false) {
        val resolvedId = studentId.ifBlank {
            currentStudentId.ifBlank {
                com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: ""
            }
        }
        if (resolvedId.isBlank()) {
            if (isRefresh) _uiState.update { it.copy(isRefreshing = false) }
            return
        }
        currentStudentId = resolvedId
        complaintsJob?.cancel()
        complaintsJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = !isRefresh && it.complaints.isEmpty(),
                    isRefreshing = isRefresh
                )
            }
            if (isRefresh) {
                delay(400)
            }
            complaintRepository.getComplaintsForStudent(resolvedId).collect { list ->
                _uiState.update { it.copy(isLoading = false, isRefreshing = false, complaints = list) }
            }
        }
    }

    fun refreshComplaints() {
        val resolvedId = currentStudentId.ifBlank {
            com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: ""
        }
        if (resolvedId.isNotBlank()) {
            loadStudentComplaints(resolvedId, isRefresh = true)
        } else {
            _uiState.update { it.copy(isRefreshing = false) }
        }
    }

    fun setStatusFilter(status: ComplaintStatus?) {
        _uiState.update { it.copy(selectedStatusFilter = status) }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    /**
     * Invokes Google Gemini 1.5 Flash to automatically detect category, priority,
     * department, summary, and initial troubleshooting steps.
     */
    fun analyzeWithGemini(title: String, description: String) {
        if (description.isBlank()) {
            _uiState.update { it.copy(aiErrorMessage = "Please describe the problem before analyzing.") }
            return
        }

        viewModelScope.launch {
            analyzeWithGeminiUseCase(title, description).collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        _uiState.update { it.copy(isAiAnalyzing = true, aiErrorMessage = null) }
                    }
                    is Resource.Success -> {
                        _uiState.update {
                            it.copy(
                                isAiAnalyzing = false,
                                aiAnalysisResult = result.data,
                                aiErrorMessage = null
                            )
                        }
                    }
                    is Resource.Error -> {
                        _uiState.update {
                            it.copy(
                                isAiAnalyzing = false,
                                aiErrorMessage = result.message
                            )
                        }
                    }
                }
            }
        }
    }

    fun clearAiAnalysis() {
        _uiState.update { it.copy(aiAnalysisResult = null, aiErrorMessage = null) }
    }

    fun submitComplaint(
        currentUser: User,
        title: String,
        description: String,
        category: String,
        priority: String,
        department: String,
        hostel: String,
        block: String,
        room: String,
        imageUri: Uri?,
        aiSummary: String = "",
        aiRecommendation: String = ""
    ) {
        if (title.isBlank() || description.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter both title and description.") }
            return
        }

        viewModelScope.launch {
            val resolvedStudentId = currentUser.userId.ifBlank {
                currentStudentId.ifBlank {
                    com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: ""
                }
            }
            val resolvedStudentName = currentUser.fullName.ifBlank {
                currentUser.email.ifBlank { "Hostel Resident" }
            }
            val uniqueId = complaintRepository.generateUniqueComplaintId()
            val newComplaint = Complaint(
                complaintId = uniqueId,
                studentId = resolvedStudentId,
                studentName = resolvedStudentName,
                title = title.trim(),
                description = description.trim(),
                category = category,
                priority = priority,
                department = department,
                hostel = hostel.ifBlank { currentUser.hostelName },
                block = block.ifBlank { currentUser.blockNumber },
                roomNumber = room.ifBlank { currentUser.roomNumber },
                status = ComplaintStatus.SUBMITTED.displayName,
                aiSummary = aiSummary,
                aiRecommendation = aiRecommendation
            )

            complaintRepository.submitComplaint(newComplaint, imageUri).collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
                    }
                    is Resource.Success -> {
                        val currentList = _uiState.value.complaints
                        val updatedList = listOf(result.data) + currentList.filterNot { it.complaintId == result.data.complaintId }
                        _uiState.update {
                            it.copy(
                                isSubmitting = false,
                                submissionSuccessComplaint = result.data,
                                complaints = updatedList,
                                successMessage = "Complaint #${result.data.complaintId} submitted successfully!"
                            )
                        }
                    }
                    is Resource.Error -> {
                        _uiState.update {
                            it.copy(isSubmitting = false, errorMessage = result.message)
                        }
                    }
                }
            }
        }
    }

    fun getComplaintStream(complaintId: String): Flow<Complaint?> {
        return complaintRepository.getComplaintById(complaintId)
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
                senderRole = UserRole.STUDENT.name,
                message = message
            ).collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        _uiState.update { it.copy(isSendingMessage = true, chatErrorMessage = null) }
                    }
                    is Resource.Success -> {
                        _uiState.update {
                            it.copy(
                                isSendingMessage = false,
                                chatErrorMessage = null,
                                successMessage = "Message sent to warden & admin."
                            )
                        }
                    }
                    is Resource.Error -> {
                        _uiState.update {
                            it.copy(isSendingMessage = false, chatErrorMessage = result.message)
                        }
                    }
                }
            }
        }
    }

    fun deleteComplaint(complaintId: String, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            complaintRepository.deleteComplaint(complaintId).collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
                    }
                    is Resource.Success -> {
                        _uiState.update { state ->
                            state.copy(
                                isLoading = false,
                                complaints = state.complaints.filterNot { it.complaintId == complaintId },
                                successMessage = "Complaint #$complaintId removed."
                            )
                        }
                        onDeleted()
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

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null, chatErrorMessage = null) }
    }

    fun submitFeedback(
        complaintId: String,
        studentId: String,
        studentName: String,
        rating: Int,
        comments: String
    ) {
        viewModelScope.launch {
            complaintRepository.submitFeedback(complaintId, studentId, studentName, rating, comments).collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        _uiState.update { it.copy(isLoading = true) }
                    }
                    is Resource.Success -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                successMessage = "Thank you for your rating and feedback!"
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

    fun addAdditionalInfo(complaintId: String, info: String) {
        if (info.isBlank()) return
        viewModelScope.launch {
            complaintRepository.addComplaintCommunication(complaintId, info).collect { result ->
                when (result) {
                    is Resource.Loading -> {}
                    is Resource.Success -> {
                        _uiState.update { it.copy(successMessage = "Additional information sent to maintenance.") }
                    }
                    is Resource.Error -> {
                        _uiState.update { it.copy(errorMessage = result.message) }
                    }
                }
            }
        }
    }

    fun clearSubmissionState() {
        _uiState.update {
            it.copy(
                isSubmitting = false,
                submissionSuccessComplaint = null,
                errorMessage = null,
                successMessage = null,
                aiAnalysisResult = null,
                aiErrorMessage = null
            )
        }
    }
}
