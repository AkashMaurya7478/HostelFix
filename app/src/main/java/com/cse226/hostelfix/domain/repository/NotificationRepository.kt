package com.cse226.hostelfix.domain.repository

import com.cse226.hostelfix.data.model.NotificationItem
import com.cse226.hostelfix.domain.model.Resource
import kotlinx.coroutines.flow.Flow

/**
 * Domain repository contract for in-app notifications and read-state management.
 */
interface NotificationRepository {
    fun getNotificationsForUser(userId: String): Flow<List<NotificationItem>>

    fun markAsRead(notificationId: String): Flow<Resource<Unit>>

    fun markAllAsRead(userId: String): Flow<Resource<Unit>>

    fun createNotification(notification: NotificationItem): Flow<Resource<Unit>>
}
