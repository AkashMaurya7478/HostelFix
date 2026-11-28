package com.cse226.hostelfix.data.model

import com.google.firebase.firestore.IgnoreExtraProperties

/**
 * In-app and push notification record stored in Firestore under 'notifications/{notificationId}'.
 */
@IgnoreExtraProperties
data class NotificationItem(
    val notificationId: String = "",
    val userId: String = "",
    val complaintId: String = "",
    val title: String = "",
    val message: String = "",
    val type: String = "STATUS_UPDATED",
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
