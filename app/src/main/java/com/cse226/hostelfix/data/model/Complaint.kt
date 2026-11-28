package com.cse226.hostelfix.data.model

import com.google.firebase.firestore.IgnoreExtraProperties

/**
 * Complaint entity stored in Firestore under 'complaints/{complaintId}'.
 * Satisfies all CSE226 schema requirements.
 */
@IgnoreExtraProperties
data class Complaint(
    val complaintId: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "Other",
    val priority: String = ComplaintPriority.MEDIUM.displayName,
    val department: String = "General Maintenance",
    val hostel: String = "",
    val block: String = "",
    val roomNumber: String = "",
    val imageUrl: String = "",
    val status: String = ComplaintStatus.SUBMITTED.displayName,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val assignedTo: String = "Unassigned",
    val aiSummary: String = "",
    val aiRecommendation: String = "",
    val studentFeedback: String? = null,
    val rating: Int? = null
) {
    fun getComplaintStatus(): ComplaintStatus = ComplaintStatus.fromString(status)
    fun getComplaintPriority(): ComplaintPriority = ComplaintPriority.fromString(priority)
}
