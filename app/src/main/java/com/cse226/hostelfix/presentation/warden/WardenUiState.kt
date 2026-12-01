package com.cse226.hostelfix.presentation.warden

import com.cse226.hostelfix.data.model.Complaint
import com.cse226.hostelfix.data.model.ComplaintPriority
import com.cse226.hostelfix.data.model.ComplaintStatus

/**
 * State representation for hostel-specific Warden operations and block tracking.
 */
data class WardenUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val assignedHostel: String = "",
    val complaints: List<Complaint> = emptyList(),
    val selectedBlockFilter: String? = null,
    val selectedStatusFilter: ComplaintStatus? = null,
    val selectedPriorityFilter: ComplaintPriority? = null,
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

    val filteredComplaints: List<Complaint>
        get() = activeComplaints.filter { complaint ->
            val matchesBlock = selectedBlockFilter == null || complaint.block.equals(selectedBlockFilter, ignoreCase = true)
            val matchesStatus = selectedStatusFilter == null || complaint.getComplaintStatus() == selectedStatusFilter
            val matchesPriority = selectedPriorityFilter == null || complaint.getComplaintPriority() == selectedPriorityFilter

            val matchesQuery = searchQuery.isBlank() ||
                complaint.complaintId.contains(searchQuery, ignoreCase = true) ||
                complaint.title.contains(searchQuery, ignoreCase = true) ||
                complaint.studentName.contains(searchQuery, ignoreCase = true) ||
                complaint.roomNumber.contains(searchQuery, ignoreCase = true)

            matchesBlock && matchesStatus && matchesPriority && matchesQuery
        }
}
