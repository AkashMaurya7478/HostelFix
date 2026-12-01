package com.cse226.hostelfix.data.model

import com.google.firebase.firestore.IgnoreExtraProperties

/**
 * Chat message attached to a complaint under 'complaints/{complaintId}/messages/{messageId}'.
 */
@IgnoreExtraProperties
data class ChatMessage(
    val messageId: String = "",
    val complaintId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderRole: String = UserRole.STUDENT.name,
    val message: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
