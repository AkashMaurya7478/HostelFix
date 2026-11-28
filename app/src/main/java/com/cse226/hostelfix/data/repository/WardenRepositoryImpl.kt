package com.cse226.hostelfix.data.repository

import com.cse226.hostelfix.data.model.Complaint
import com.cse226.hostelfix.data.model.ComplaintPriority
import com.cse226.hostelfix.data.model.ComplaintStatus
import com.cse226.hostelfix.domain.model.Resource
import com.cse226.hostelfix.domain.repository.WardenRepository
import com.cse226.hostelfix.utils.Constants
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import java.util.UUID

/**
 * Concrete implementation of WardenRepository scoped to assigned hostels and blocks.
 */
class WardenRepositoryImpl(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : WardenRepository {

    override fun getComplaintsForHostel(hostelName: String): Flow<List<Complaint>> = callbackFlow {
        val baseQuery = firestore.collection(Constants.COLLECTION_COMPLAINTS)
        val query = if (hostelName.isNotBlank() && !hostelName.equals("All", ignoreCase = true)) {
            baseQuery.whereEqualTo("hostel", hostelName)
        } else {
            baseQuery
        }

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                android.util.Log.e("HostelFix", "Firestore error fetching hostel complaints: ${error.message}", error)
                trySend(emptyList())
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { doc ->
                doc.toObject(Complaint::class.java)?.let {
                    if (it.complaintId.isBlank()) it.copy(complaintId = doc.id) else it
                }
            }?.sortedByDescending { it.createdAt } ?: emptyList()
            trySend(list)
        }

        awaitClose { listener.remove() }
    }

    override fun getComplaintById(complaintId: String): Flow<Complaint?> = callbackFlow {
        val listener = firestore.collection(Constants.COLLECTION_COMPLAINTS)
            .document(complaintId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(null)
                    return@addSnapshotListener
                }
                val complaint = snapshot?.toObject(Complaint::class.java)?.let {
                    if (it.complaintId.isBlank()) it.copy(complaintId = snapshot.id) else it
                }
                trySend(complaint)
            }

        awaitClose { listener.remove() }
    }

    override fun updateComplaintStatus(
        complaintId: String,
        studentId: String,
        newStatus: ComplaintStatus
    ): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        try {
            val updateData = mapOf(
                "status" to newStatus.displayName,
                "updatedAt" to System.currentTimeMillis()
            )

            firestore.collection(Constants.COLLECTION_COMPLAINTS)
                .document(complaintId)
                .update(updateData)
                .await()

            // Push notification to student (triggers heads-up notification on student's phone via NotificationSyncManager)
            if (studentId.isNotBlank()) {
                val notificationData = mapOf(
                    "notificationId" to UUID.randomUUID().toString(),
                    "userId" to studentId,
                    "complaintId" to complaintId,
                    "title" to "Warden Updated Complaint Status",
                    "message" to "Complaint #${complaintId} has been marked as ${newStatus.displayName} by your hostel warden.",
                    "createdAt" to System.currentTimeMillis(),
                    "isRead" to false
                )
                firestore.collection(Constants.COLLECTION_NOTIFICATIONS)
                    .add(notificationData)
                    .await()
            }

            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Failed to update complaint status."))
        }
    }

    override fun assignStaff(
        complaintId: String,
        studentId: String,
        department: String,
        assignedToStaff: String,
        priority: ComplaintPriority
    ): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        try {
            val updateData = mapOf(
                "department" to department,
                "assignedTo" to assignedToStaff.trim(),
                "priority" to priority.displayName,
                "status" to ComplaintStatus.ASSIGNED.displayName,
                "updatedAt" to System.currentTimeMillis()
            )

            firestore.collection(Constants.COLLECTION_COMPLAINTS)
                .document(complaintId)
                .update(updateData)
                .await()

            // Push notification to student (triggers heads-up notification on student's phone via NotificationSyncManager)
            if (studentId.isNotBlank()) {
                val notificationData = mapOf(
                    "notificationId" to UUID.randomUUID().toString(),
                    "userId" to studentId,
                    "complaintId" to complaintId,
                    "title" to "Maintenance Staff Assigned",
                    "message" to "Your hostel warden assigned $department (Staff: $assignedToStaff) to #${complaintId}.",
                    "createdAt" to System.currentTimeMillis(),
                    "isRead" to false
                )
                firestore.collection(Constants.COLLECTION_NOTIFICATIONS)
                    .add(notificationData)
                    .await()
            }

            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Failed to assign staff."))
        }
    }
}
