package com.cse226.hostelfix.presentation.student

import com.cse226.hostelfix.data.model.AiAnalysisResult
import com.cse226.hostelfix.data.model.Complaint
import com.cse226.hostelfix.data.model.ComplaintStatus

/**
 * State representation for Student dashboard, complaint submissions, and Gemini AI analysis.
 */
data class StudentUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val complaints: List<Complaint> = emptyList(),
    val selectedStatusFilter: ComplaintStatus? = null,
    val searchQuery: String = "",
    val isSubmitting: Boolean = false,
    val submissionSuccessComplaint: Complaint? = null,
    val isSendingMessage: Boolean = false,
    val chatErrorMessage: String? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    // Gemini AI Analysis State
    val isAiAnalyzing: Boolean = false,
    val aiAnalysisResult: AiAnalysisResult? = null,
    val aiErrorMessage: String? = null
) {
    val totalCount: Int
        get() = complaints.size

    val pendingCount: Int
        get() = complaints.count {
            val status = it.getComplaintStatus()
            status == ComplaintStatus.SUBMITTED || status == ComplaintStatus.UNDER_REVIEW
        }

    val inProgressCount: Int
        get() = complaints.count {
            val status = it.getComplaintStatus()
            status == ComplaintStatus.ASSIGNED || status == ComplaintStatus.IN_PROGRESS
        }

    val resolvedCount: Int
        get() = complaints.count { it.getComplaintStatus() == ComplaintStatus.RESOLVED }

    val activeComplaints: List<Complaint>
        get() = complaints.filter { it.getComplaintStatus() != ComplaintStatus.RESOLVED }

    val resolvedComplaints: List<Complaint>
        get() = complaints.filter { it.getComplaintStatus() == ComplaintStatus.RESOLVED }

    val filteredComplaints: List<Complaint>
        get() = activeComplaints.filter { complaint ->
            val matchesStatus = selectedStatusFilter == null || complaint.getComplaintStatus() == selectedStatusFilter
            val matchesQuery = searchQuery.isBlank() ||
                complaint.complaintId.contains(searchQuery, ignoreCase = true) ||
                complaint.title.contains(searchQuery, ignoreCase = true) ||
                complaint.category.contains(searchQuery, ignoreCase = true)
            matchesStatus && matchesQuery
        }
}
