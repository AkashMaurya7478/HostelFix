package com.cse226.hostelfix.data.repository

import com.cse226.hostelfix.data.model.ChatMessage
import com.cse226.hostelfix.data.model.Complaint
import com.cse226.hostelfix.data.model.UserRole
import com.cse226.hostelfix.domain.model.Resource
import com.cse226.hostelfix.domain.repository.ChatRepository
import com.cse226.hostelfix.utils.Constants
import com.cse226.hostelfix.utils.StaffNotificationHelper
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import java.util.UUID

/**
 * Firestore-backed complaint chat repository using 'complaints/{complaintId}/messages/{messageId}'.
 * Automatically notifies Wardens & Admins when a student posts, and notifies the Student when staff reply.
 */
class ChatRepositoryImpl(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : ChatRepository {

    override fun getMessages(complaintId: String): Flow<List<ChatMessage>> = callbackFlow {
        if (complaintId.isBlank()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val listener = firestore.collection(Constants.COLLECTION_COMPLAINTS)
            .document(complaintId)
            .collection(Constants.SUBCOLLECTION_MESSAGES)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    android.util.Log.e("HostelFix", "Firestore error fetching chat messages: ${error.message}", error)
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(ChatMessage::class.java)?.let {
                        if (it.messageId.isBlank()) it.copy(messageId = doc.id) else it
                    }
                }?.sortedBy { it.createdAt } ?: emptyList()
                trySend(list)
            }

        awaitClose { listener.remove() }
    }

    override fun sendMessage(
        complaint: Complaint,
        senderId: String,
        senderName: String,
        senderRole: String,
        message: String
    ): Flow<Resource<Unit>> = flow {
        val trimmed = message.trim()
        if (trimmed.isBlank() || complaint.complaintId.isBlank() || senderId.isBlank()) {
            emit(Resource.Error("Message cannot be empty."))
            return@flow
        }

        emit(Resource.Loading)
        try {
            val messageId = UUID.randomUUID().toString()
            val chatMessage = ChatMessage(
                messageId = messageId,
                complaintId = complaint.complaintId,
                senderId = senderId,
                senderName = senderName.ifBlank { senderRole },
                senderRole = senderRole,
                message = trimmed,
                createdAt = System.currentTimeMillis()
            )

            firestore.collection(Constants.COLLECTION_COMPLAINTS)
                .document(complaint.complaintId)
                .collection(Constants.SUBCOLLECTION_MESSAGES)
                .document(messageId)
                .set(chatMessage)
                .await()

            // Dispatch notifications to the opposite party (best-effort so notification delivery doesn't block chat)
            try {
                val role = UserRole.fromString(senderRole)
                if (role == UserRole.STUDENT) {
                    val recipients = mutableSetOf<String>()
                    recipients.addAll(StaffNotificationHelper.getTargetWardenIds(firestore, complaint.hostel))
                    recipients.addAll(StaffNotificationHelper.getTargetAdminIds(firestore))
                    recipients.remove(senderId)

                    for (recipientId in recipients) {
                        StaffNotificationHelper.sendNotification(
                            firestore = firestore,
                            userId = recipientId,
                            complaintId = complaint.complaintId,
                            title = "Student Message on #${complaint.complaintId}",
                            message = "${chatMessage.senderName} (${complaint.hostel} - ${complaint.roomNumber}): $trimmed",
                            type = "CHAT_MESSAGE",
                            isRead = false
                        )
                    }
                } else {
                    if (complaint.studentId.isNotBlank() && complaint.studentId != senderId) {
                        val roleLabel = if (role == UserRole.ADMIN) "Admin" else "Warden"
                        StaffNotificationHelper.sendNotification(
                            firestore = firestore,
                            userId = complaint.studentId,
                            complaintId = complaint.complaintId,
                            title = "$roleLabel Reply on #${complaint.complaintId}",
                            message = "${chatMessage.senderName}: $trimmed",
                            type = "CHAT_MESSAGE",
                            isRead = false
                        )
                    }
                }
            } catch (e: Exception) {
                android.util.Log.w("HostelFix", "Chat notification dispatch warning: ${e.message}")
            }

            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Failed to send message."))
        }
    }
}
