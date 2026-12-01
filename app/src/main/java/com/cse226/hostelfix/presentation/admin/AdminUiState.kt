package com.cse226.hostelfix.presentation.admin

import com.cse226.hostelfix.data.model.Complaint
import com.cse226.hostelfix.data.model.ComplaintPriority
import com.cse226.hostelfix.data.model.ComplaintStatus
import com.cse226.hostelfix.data.model.Feedback

/**
 * State representation for campus administration dashboards and operations.
 */
data class AdminUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val complaints: List<Complaint> = emptyList(),
    val feedbackList: List<Feedback> = emptyList(),
    val selectedStatusFilter: ComplaintStatus? = null,
    val selectedCategoryFilter: String? = null,
    val selectedPriorityFilter: ComplaintPriority? = null,
    val selectedHostelFilter: String? = null,
    val searchQuery: String = "",
    val isSendingMessage: Boolean = false,
    val chatErrorMessage: String? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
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

    val highPriorityCount: Int
        get() = activeComplaints.count {
            val priority = it.getComplaintPriority()
            val status = it.getComplaintStatus()
            priority == ComplaintPriority.HIGH && status != ComplaintStatus.REJECTED
        }

    val averageRating: Double
        get() = if (feedbackList.isEmpty()) 0.0 else feedbackList.map { it.rating }.average()

    val filteredComplaints: List<Complaint>
        get() = activeComplaints.filter { complaint ->
            val matchesStatus = selectedStatusFilter == null || complaint.getComplaintStatus() == selectedStatusFilter
            val matchesCategory = selectedCategoryFilter == null || complaint.category.equals(selectedCategoryFilter, ignoreCase = true)
            val matchesPriority = selectedPriorityFilter == null || complaint.getComplaintPriority() == selectedPriorityFilter
            val matchesHostel = selectedHostelFilter == null || complaint.hostel.equals(selectedHostelFilter, ignoreCase = true)

            val matchesQuery = searchQuery.isBlank() ||
                complaint.complaintId.contains(searchQuery, ignoreCase = true) ||
                complaint.title.contains(searchQuery, ignoreCase = true) ||
                complaint.studentName.contains(searchQuery, ignoreCase = true) ||
                complaint.roomNumber.contains(searchQuery, ignoreCase = true)

            matchesStatus && matchesCategory && matchesPriority && matchesHostel && matchesQuery
        }
}
