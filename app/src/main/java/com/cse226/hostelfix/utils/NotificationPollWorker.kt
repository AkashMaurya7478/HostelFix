package com.cse226.hostelfix.utils

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.cse226.hostelfix.data.model.NotificationItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

/**
 * Background WorkManager worker that periodically checks Firestore for unread notifications
 * even when the app process is closed (fallback when FCM Cloud Functions are not deployed).
 */
class NotificationPollWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return Result.success()
        return try {
            val snapshot = FirebaseFirestore.getInstance()
                .collection(Constants.COLLECTION_NOTIFICATIONS)
                .whereEqualTo("userId", uid)
                .get()
                .await()

            val prefs = applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val notifiedSet = prefs.getStringSet(KEY_NOTIFIED_IDS, emptySet())?.toMutableSet() ?: mutableSetOf()
            var changed = false

            for (doc in snapshot.documents) {
                val isRead = doc.getBoolean("isRead") ?: doc.getBoolean("read") ?: false
                if (!isRead && !notifiedSet.contains(doc.id)) {
                    val item = doc.toObject(NotificationItem::class.java) ?: continue
                    NotificationHelper.showNotification(
                        context = applicationContext,
                        title = item.title.ifBlank { "HostelFix Update" },
                        message = item.message.ifBlank { "You have a new update." },
                        complaintId = item.complaintId.ifBlank { doc.getString("complaintId") ?: "" }
                    )
                    notifiedSet.add(doc.id)
                    changed = true
                }
            }

            if (changed) {
                saveNotifiedSet(prefs, notifiedSet)
            }
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }

    companion object {
        private const val WORK_NAME = "hostelfix_notification_poll"
        private const val PREFS_NAME = "hostelfix_notified_prefs"
        private const val KEY_NOTIFIED_IDS = "notified_ids"

        fun isAlreadyNotified(context: Context, id: String): Boolean {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return prefs.getStringSet(KEY_NOTIFIED_IDS, emptySet())?.contains(id) == true
        }

        fun markAsNotified(context: Context, id: String) {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val set = prefs.getStringSet(KEY_NOTIFIED_IDS, emptySet())?.toMutableSet() ?: mutableSetOf()
            if (set.add(id)) {
                saveNotifiedSet(prefs, set)
            }
        }

        private fun saveNotifiedSet(prefs: android.content.SharedPreferences, set: Set<String>) {
            val trimmed = if (set.size > 200) set.toList().takeLast(200).toSet() else set
            prefs.edit().putStringSet(KEY_NOTIFIED_IDS, trimmed).apply()
        }

        fun schedule(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = PeriodicWorkRequestBuilder<NotificationPollWorker>(15, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context.applicationContext).cancelUniqueWork(WORK_NAME)
        }
    }
}
