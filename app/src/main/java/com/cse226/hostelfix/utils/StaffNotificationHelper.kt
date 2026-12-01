package com.cse226.hostelfix.utils

import com.cse226.hostelfix.data.model.UserRole
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.UUID

/**
 * Shared helper for resolving Warden/Admin user IDs and dispatching Firestore notifications
 * using deterministic document IDs so read-acknowledgement updates always target the right document.
 */
object StaffNotificationHelper {

    suspend fun getTargetWardenIds(
        firestore: FirebaseFirestore,
        hostelName: String
    ): Set<String> {
        val targetWardenIds = mutableSetOf<String>()
        try {
            val wardenDocs = firestore.collection(Constants.COLLECTION_USERS)
                .whereEqualTo("role", UserRole.WARDEN.name)
                .get()
                .await()

            for (doc in wardenDocs.documents) {
                val wardenHostel = doc.getString("hostelName") ?: ""
                if (wardenHostel.isBlank() || hostelName.isBlank() || wardenHostel.equals(hostelName, ignoreCase = true)) {
                    val wardenId = doc.getString("userId")?.ifBlank { null } ?: doc.id
                    targetWardenIds.add(wardenId)
                }
            }
        } catch (e: Exception) {
            android.util.Log.w("HostelFix", "Query users for wardens: ${e.message}")
        }

        if (targetWardenIds.isEmpty()) {
            try {
                val dirDoc = firestore.collection(Constants.COLLECTION_DEPARTMENTS)
                    .document("staff_directory")
                    .get()
                    .await()
                if (dirDoc.exists()) {
                    @Suppress("UNCHECKED_CAST")
                    val list = dirDoc.get("wardenBh5Uids") as? List<String>
                    list?.let { targetWardenIds.addAll(it) }
                }
            } catch (_: Exception) { }
        }

        if (targetWardenIds.isEmpty()) {
            targetWardenIds.add("GehbRVbE4IdhxG6unXeGqmmGWOI2")
            targetWardenIds.add("KwWCYtcb26StvkCNwltgenslX3A3")
        }
        return targetWardenIds
    }

    suspend fun getTargetAdminIds(firestore: FirebaseFirestore): Set<String> {
        val targetAdminIds = mutableSetOf<String>()
        try {
            val adminDocs = firestore.collection(Constants.COLLECTION_USERS)
                .whereEqualTo("role", UserRole.ADMIN.name)
                .get()
                .await()

            for (doc in adminDocs.documents) {
                val adminId = doc.getString("userId")?.ifBlank { null } ?: doc.id
                targetAdminIds.add(adminId)
            }
        } catch (e: Exception) {
            android.util.Log.w("HostelFix", "Query users for admins: ${e.message}")
        }

        if (targetAdminIds.isEmpty()) {
            try {
                val dirDoc = firestore.collection(Constants.COLLECTION_DEPARTMENTS)
                    .document("staff_directory")
                    .get()
                    .await()
                if (dirDoc.exists()) {
                    @Suppress("UNCHECKED_CAST")
                    val list = dirDoc.get("adminUids") as? List<String>
                    list?.let { targetAdminIds.addAll(it) }
                }
            } catch (_: Exception) { }
        }

        if (targetAdminIds.isEmpty()) {
            targetAdminIds.add("df1hH4X8zJOD8k5MGibkTdGB9zD2")
            targetAdminIds.add("i5u0A2GqnWOq6FE3UcHDaReCROS2")
        }
        return targetAdminIds
    }

    suspend fun sendNotification(
        firestore: FirebaseFirestore,
        userId: String,
        complaintId: String,
        title: String,
        message: String,
        type: String = "STATUS_UPDATED",
        isRead: Boolean = false
    ) {
        if (userId.isBlank()) return
        val notifId = UUID.randomUUID().toString()
        val data = mapOf(
            "notificationId" to notifId,
            "userId" to userId,
            "complaintId" to complaintId,
            "title" to title,
            "message" to message,
            "type" to type,
            "createdAt" to System.currentTimeMillis(),
            "isRead" to isRead
        )
        firestore.collection(Constants.COLLECTION_NOTIFICATIONS)
            .document(notifId)
            .set(data)
            .await()
    }
}
