package com.cse226.hostelfix.domain.repository

import com.cse226.hostelfix.data.model.ChatMessage
import com.cse226.hostelfix.data.model.Complaint
import com.cse226.hostelfix.domain.model.Resource
import kotlinx.coroutines.flow.Flow

/**
 * Repository contract for two-way real-time chat between Student, Warden, and Admin on a complaint.
 */
interface ChatRepository {
    fun getMessages(complaintId: String): Flow<List<ChatMessage>>

    fun sendMessage(
        complaint: Complaint,
        senderId: String,
        senderName: String,
        senderRole: String,
        message: String
    ): Flow<Resource<Unit>>
}
