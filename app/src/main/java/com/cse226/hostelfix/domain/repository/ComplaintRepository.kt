package com.cse226.hostelfix.domain.repository

import android.net.Uri
import com.cse226.hostelfix.data.model.Complaint
import com.cse226.hostelfix.domain.model.Resource
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for complaint operations, media uploads, and student feedback.
 */
interface ComplaintRepository {
    fun generateUniqueComplaintId(): String

    fun submitComplaint(
        complaint: Complaint,
        imageUri: Uri?
    ): Flow<Resource<Complaint>>

    fun getComplaintsForStudent(studentId: String): Flow<List<Complaint>>

    fun getComplaintById(complaintId: String): Flow<Complaint?>

    fun submitFeedback(
        complaintId: String,
        studentId: String,
        studentName: String,
        rating: Int,
        comments: String
    ): Flow<Resource<Unit>>

    fun addComplaintCommunication(
        complaintId: String,
        additionalInfo: String
    ): Flow<Resource<Unit>>

    fun deleteComplaint(complaintId: String): Flow<Resource<Unit>>
}
