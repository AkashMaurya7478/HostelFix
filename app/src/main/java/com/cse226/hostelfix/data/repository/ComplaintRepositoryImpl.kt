package com.cse226.hostelfix.data.repository

import android.net.Uri
import com.cse226.hostelfix.data.model.Complaint
import com.cse226.hostelfix.data.model.Feedback
import com.cse226.hostelfix.domain.model.Resource
import com.cse226.hostelfix.domain.repository.ComplaintRepository
import com.cse226.hostelfix.utils.Constants
import com.cse226.hostelfix.utils.StaffNotificationHelper
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * Concrete implementation of ComplaintRepository using Firebase Firestore and Storage.
 */
class ComplaintRepositoryImpl(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val storage: FirebaseStorage = FirebaseStorage.getInstance()
) : ComplaintRepository {

    override fun generateUniqueComplaintId(): String {
        val dateFormat = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
        val dateStr = dateFormat.format(Date())
        val randomDigits = (1000..9999).random()
        return "HF-$dateStr-$randomDigits"
    }

    override fun submitComplaint(
        complaint: Complaint,
        imageUri: Uri?
    ): Flow<Resource<Complaint>> = flow {
        emit(Resource.Loading)
        try {
            var downloadUrl = ""

            // Upload image to Firebase Storage if provided
            if (imageUri != null) {
                val storageRef = storage.reference
                    .child(Constants.STORAGE_COMPLAINT_IMAGES)
                    .child(complaint.complaintId)
                    .child("attachment_${System.currentTimeMillis()}.jpg")

                storageRef.putFile(imageUri).await()
                downloadUrl = storageRef.downloadUrl.await().toString()
            }

            val finalComplaint = complaint.copy(
                imageUrl = downloadUrl,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )

            // Save to Firestore
            firestore.collection(Constants.COLLECTION_COMPLAINTS)
                .document(finalComplaint.complaintId)
                .set(finalComplaint)
                .await()

            // In-app activity log for student (marked isRead=true so student is NOT buzzed for their own action)
            StaffNotificationHelper.sendNotification(
                firestore = firestore,
                userId = finalComplaint.studentId,
                complaintId = finalComplaint.complaintId,
                title = "Complaint Registered",
                message = "Complaint #${finalComplaint.complaintId} (${finalComplaint.title}) has been registered.",
                type = "COMPLAINT_SUBMITTED",
                isRead = true
            )

            // Notify Wardens responsible for this hostel
            val targetWardenIds = StaffNotificationHelper.getTargetWardenIds(firestore, finalComplaint.hostel)
            for (wardenId in targetWardenIds) {
                StaffNotificationHelper.sendNotification(
                    firestore = firestore,
                    userId = wardenId,
                    complaintId = finalComplaint.complaintId,
                    title = "New Complaint #${finalComplaint.complaintId}",
                    message = "[${finalComplaint.hostel} - Room ${finalComplaint.roomNumber}] ${finalComplaint.title} (${finalComplaint.category})",
                    type = "NEW_COMPLAINT",
                    isRead = false
                )
            }

            // Notify Campus Administrators
            val targetAdminIds = StaffNotificationHelper.getTargetAdminIds(firestore)
            for (adminId in targetAdminIds) {
                StaffNotificationHelper.sendNotification(
                    firestore = firestore,
                    userId = adminId,
                    complaintId = finalComplaint.complaintId,
                    title = "New Complaint #${finalComplaint.complaintId}",
                    message = "[${finalComplaint.hostel} - Room ${finalComplaint.roomNumber}] ${finalComplaint.title} (${finalComplaint.category})",
                    type = "NEW_COMPLAINT",
                    isRead = false
                )
            }

            emit(Resource.Success(finalComplaint))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Failed to submit complaint."))
        }
    }

    override fun getComplaintsForStudent(studentId: String): Flow<List<Complaint>> = callbackFlow {
        // Query by studentId without compounding with orderBy to avoid requiring a composite index in Firestore.
        // Results are sorted in memory by createdAt descending.
        val listener = firestore.collection(Constants.COLLECTION_COMPLAINTS)
            .whereEqualTo("studentId", studentId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    android.util.Log.e("HostelFix", "Firestore error fetching complaints for student: ${error.message}", error)
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val complaints = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Complaint::class.java)?.let {
                        if (it.complaintId.isBlank()) it.copy(complaintId = doc.id) else it
                    }
                }?.sortedByDescending { it.createdAt } ?: emptyList()
                trySend(complaints)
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

    override fun submitFeedback(
        complaintId: String,
        studentId: String,
        studentName: String,
        rating: Int,
        comments: String
    ): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        try {
            val feedbackId = UUID.randomUUID().toString()
            val feedback = Feedback(
                feedbackId = feedbackId,
                complaintId = complaintId,
                studentId = studentId,
                studentName = studentName,
                rating = rating,
                comments = comments.trim(),
                createdAt = System.currentTimeMillis()
            )

            // Save feedback entry
            firestore.collection(Constants.COLLECTION_FEEDBACK)
                .document(feedbackId)
                .set(feedback)
                .await()

            // Update complaint document with student feedback & rating
            firestore.collection(Constants.COLLECTION_COMPLAINTS)
                .document(complaintId)
                .update(
                    mapOf(
                        "rating" to rating,
                        "studentFeedback" to comments.trim(),
                        "updatedAt" to System.currentTimeMillis()
                    )
                )
                .await()

            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Failed to submit feedback."))
        }
    }

    override fun addComplaintCommunication(
        complaintId: String,
        additionalInfo: String
    ): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        try {
            val docRef = firestore.collection(Constants.COLLECTION_COMPLAINTS).document(complaintId)
            val snapshot = docRef.get().await()
            val currentDesc = snapshot.getString("description") ?: ""
            val updatedDesc = "$currentDesc\n\n[Student Update - ${SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())}]: ${additionalInfo.trim()}"

            docRef.update(
                mapOf(
                    "description" to updatedDesc,
                    "updatedAt" to System.currentTimeMillis()
                )
            ).await()

            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Failed to send update."))
        }
    }

    override fun deleteComplaint(complaintId: String): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        if (complaintId.isBlank()) {
            emit(Resource.Error("Invalid complaint ID."))
            return@flow
        }
        try {
            firestore.collection(Constants.COLLECTION_COMPLAINTS)
                .document(complaintId)
                .delete()
                .await()

            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Failed to delete complaint."))
        }
    }
}
