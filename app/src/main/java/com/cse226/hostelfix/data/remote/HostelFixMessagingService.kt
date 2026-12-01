package com.cse226.hostelfix.data.remote

import com.cse226.hostelfix.data.repository.AuthRepositoryImpl
import com.cse226.hostelfix.utils.NotificationHelper
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Handles incoming push notifications from Firebase Cloud Messaging,
 * generates heads-up notifications, and supports deep-linking into specific complaints.
 */
class HostelFixMessagingService : FirebaseMessagingService() {

    private val authRepository by lazy { AuthRepositoryImpl() }
    private val serviceScope = CoroutineScope(Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        serviceScope.launch {
            authRepository.updateFcmToken(token)
        }
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        val title = remoteMessage.notification?.title
            ?: remoteMessage.data["title"]
            ?: "HostelFix Notification"

        val body = remoteMessage.notification?.body
            ?: remoteMessage.data["message"]
            ?: "Your complaint has received an update."

        val complaintId = remoteMessage.data["complaintId"] ?: ""

        NotificationHelper.showNotification(
            context = applicationContext,
            title = title,
            message = body,
            complaintId = complaintId
        )
    }
}
