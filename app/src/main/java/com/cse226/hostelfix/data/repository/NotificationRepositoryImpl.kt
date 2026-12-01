package com.cse226.hostelfix.data.repository

import com.cse226.hostelfix.data.model.NotificationItem
import com.cse226.hostelfix.domain.model.Resource
import com.cse226.hostelfix.domain.repository.NotificationRepository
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
 * Concrete implementation of NotificationRepository using Cloud Firestore.
 */
class NotificationRepositoryImpl(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : NotificationRepository {

    override fun getNotificationsForUser(userId: String): Flow<List<NotificationItem>> = callbackFlow {
        if (userId.isBlank()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        // Query by userId without compounding orderBy to avoid requiring a composite index in Firestore.
        val listener = firestore.collection(Constants.COLLECTION_NOTIFICATIONS)
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    android.util.Log.e("HostelFix", "Firestore error fetching notifications: ${error.message}", error)
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(NotificationItem::class.java)?.let { item ->
                        val resolvedRead = doc.getBoolean("isRead") ?: doc.getBoolean("read") ?: item.isRead
                        // Always key by Firestore document ID so markAsRead updates the exact document.
                        item.copy(notificationId = doc.id, isRead = resolvedRead)
                    }
                }?.sortedByDescending { it.createdAt } ?: emptyList()
                trySend(list)
            }

        awaitClose { listener.remove() }
    }

    override fun markAsRead(notificationId: String): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        if (notificationId.isBlank()) {
            emit(Resource.Error("Invalid notification ID."))
            return@flow
        }
        try {
            firestore.collection(Constants.COLLECTION_NOTIFICATIONS)
                .document(notificationId)
                .update("isRead", true)
                .await()
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Failed to mark notification as read."))
        }
    }

    override fun markAllAsRead(userId: String): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        if (userId.isBlank()) {
            emit(Resource.Error("User not authenticated."))
            return@flow
        }
        try {
            val snapshot = firestore.collection(Constants.COLLECTION_NOTIFICATIONS)
                .whereEqualTo("userId", userId)
                .get()
                .await()

            val unreadDocs = snapshot.documents.filter { doc ->
                !(doc.getBoolean("isRead") ?: doc.getBoolean("read") ?: false)
            }

            if (unreadDocs.isNotEmpty()) {
                unreadDocs.chunked(450).forEach { chunk ->
                    val batch = firestore.batch()
                    for (doc in chunk) {
                        batch.update(doc.reference, "isRead", true)
                    }
                    batch.commit().await()
                }
            }

            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Failed to mark all as read."))
        }
    }

    override fun createNotification(notification: NotificationItem): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        try {
            val id = notification.notificationId.ifBlank { UUID.randomUUID().toString() }
            val finalItem = notification.copy(
                notificationId = id,
                createdAt = System.currentTimeMillis()
            )

            firestore.collection(Constants.COLLECTION_NOTIFICATIONS)
                .document(id)
                .set(finalItem)
                .await()

            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Failed to send notification."))
        }
    }
}
