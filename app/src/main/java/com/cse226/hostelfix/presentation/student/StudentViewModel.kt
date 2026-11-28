package com.cse226.hostelfix.presentation.student

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cse226.hostelfix.data.model.Complaint
import com.cse226.hostelfix.data.model.ComplaintStatus
import com.cse226.hostelfix.data.model.User
import com.cse226.hostelfix.data.repository.ComplaintRepositoryImpl
import com.cse226.hostelfix.domain.model.Resource
import com.cse226.hostelfix.domain.repository.ComplaintRepository
import com.cse226.hostelfix.domain.usecase.AnalyzeComplaintWithGeminiUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel managing Student operations: complaint lists, submission, tracking, feedback,
 * and Gemini AI complaint analysis.
 */
class StudentViewModel(
    private val complaintRepository: ComplaintRepository = ComplaintRepositoryImpl(),
    private val analyzeWithGeminiUseCase: AnalyzeComplaintWithGeminiUseCase = AnalyzeComplaintWithGeminiUseCase()
) : ViewModel() {

    private val _uiState = MutableStateFlow(StudentUiState())
    val uiState: StateFlow<StudentUiState> = _uiState.asStateFlow()

    private var currentStudentId: String = ""

    init {
        // Auto-load on startup if user is authenticated in Firebase Auth
        val initialUid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
        if (!initialUid.isNullOrBlank()) {
            loadStudentComplaints(initialUid)
        }
    }

    fun loadStudentComplaints(studentId: String = "") {
        val resolvedId = studentId.ifBlank {
            currentStudentId.ifBlank {
                com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: ""
            }
        }
        if (resolvedId.isBlank()) return
        currentStudentId = resolvedId
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            complaintRepository.getComplaintsForStudent(resolvedId).collect { list ->
                _uiState.update { it.copy(isLoading = false, complaints = list) }
            }
        }
    }

    fun refreshComplaints() {
        val resolvedId = currentStudentId.ifBlank {
            com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: ""
        }
        if (resolvedId.isNotBlank()) {
            loadStudentComplaints(resolvedId)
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
