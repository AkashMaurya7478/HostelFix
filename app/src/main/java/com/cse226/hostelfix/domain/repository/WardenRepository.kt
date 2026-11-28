package com.cse226.hostelfix.domain.repository

import com.cse226.hostelfix.data.model.Complaint
import com.cse226.hostelfix.data.model.ComplaintPriority
import com.cse226.hostelfix.data.model.ComplaintStatus
import com.cse226.hostelfix.domain.model.Resource
import kotlinx.coroutines.flow.Flow

/**
 * Domain repository contract for hostel-specific Warden operations.
 */
interface WardenRepository {
    fun getComplaintsForHostel(hostelName: String): Flow<List<Complaint>>

    fun getComplaintById(complaintId: String): Flow<Complaint?>

    fun updateComplaintStatus(
        complaintId: String,
        studentId: String,
        newStatus: ComplaintStatus
    ): Flow<Resource<Unit>>

    fun assignStaff(
        complaintId: String,
        studentId: String,
        department: String,
        assignedToStaff: String,
        priority: ComplaintPriority
    ): Flow<Resource<Unit>>
}
