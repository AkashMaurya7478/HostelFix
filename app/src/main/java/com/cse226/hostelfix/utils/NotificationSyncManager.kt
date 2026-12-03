package com.cse226.hostelfix.utils

import android.content.Context
import android.util.Log
import com.cse226.hostelfix.data.model.NotificationItem
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

/**
 * Manages real-time cross-device notification synchronization.
 * Listens to Firestore for incoming notifications targeted at the currently logged-in user
 * and triggers heads-up Android system notifications in the status bar.
 */
object NotificationSyncManager {

    private const val TAG = "NotificationSyncMgr"
    private var listenerRegistration: ListenerRegistration? = null
    private var currentListeningUserId: String? = null
    private var isInitialLoad = true
    private val notifiedIds = mutableSetOf<String>()

    /**
     * Start listening for incoming notifications addressed to [userId].
     */
    fun startListening(context: Context, userId: String) {
        if (userId.isBlank()) return
        if (currentListeningUserId == userId && listenerRegistration != null) {
            return // Already active for this user
        }

        stopListening()
        currentListeningUserId = userId
        isInitialLoad = true

        Log.d(TAG, "Starting realtime notification sync for user: $userId")

        listenerRegistration = FirebaseFirestore.getInstance()
            .collection(Constants.COLLECTION_NOTIFICATIONS)
            .whereEqualTo("userId", userId)
            .whereEqualTo("isRead", false)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Notification listener error: ${error.message}", error)
                    return@addSnapshotListener
                }

                if (snapshot == null) return@addSnapshotListener

                val wasInitial = isInitialLoad
                isInitialLoad = false

                for (change in snapshot.documentChanges) {
                    if (change.type == DocumentChange.Type.ADDED) {
                        val item = change.document.toObject(NotificationItem::class.java).let {
                            if (it.notificationId.isBlank()) it.copy(notificationId = change.document.id) else it
                        }

                        val notifKey = change.document.id

                        // A notification should trigger a heads-up alert if:
                        // 1. It arrived live while the app was already listening (!wasInitial)
                        // 2. OR it was created recently (within the last 5 minutes) and not yet shown
                        val isRecent = (System.currentTimeMillis() - item.createdAt) < 300000L
                        val alreadyShown = notifiedIds.contains(notifKey) ||
                            NotificationPollWorker.isAlreadyNotified(context, notifKey)

                        if ((!wasInitial || isRecent) && !alreadyShown) {
                            notifiedIds.add(notifKey)
                            NotificationPollWorker.markAsNotified(context, notifKey)
                            Log.d(TAG, "Triggering heads-up notification: ${item.title}")
                            NotificationHelper.showNotification(
                                context = context.applicationContext,
                                title = item.title,
                                message = item.message,
                                complaintId = item.complaintId
                            )
                        } else {
                            // Suppress historic or already-shown notifications
                            notifiedIds.add(notifKey)
                        }
                    }
                }
            }
    }

    /**
     * Stop listening and release Firestore listener when user logs out.
     */
    fun stopListening() {
        if (listenerRegistration != null) {
            Log.d(TAG, "Stopping realtime notification sync.")
            listenerRegistration?.remove()
            listenerRegistration = null
            currentListeningUserId = null
            isInitialLoad = true
        }
    }
}
