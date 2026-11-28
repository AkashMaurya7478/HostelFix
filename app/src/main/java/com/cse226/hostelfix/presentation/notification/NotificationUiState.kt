package com.cse226.hostelfix.presentation.notification

import com.cse226.hostelfix.data.model.NotificationItem

/**
 * State representation for user notifications and unread badge counters.
 */
data class NotificationUiState(
    val isLoading: Boolean = false,
    val notifications: List<NotificationItem> = emptyList(),
    val errorMessage: String? = null
) {
    val unreadCount: Int
        get() = notifications.count { !it.isRead }
}
