package com.cse226.hostelfix.utils

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.cse226.hostelfix.HostelFixApp
import com.cse226.hostelfix.MainActivity
import com.google.firebase.auth.FirebaseAuth

/**
 * Sticky foreground service that keeps Firestore's real-time [NotificationSyncManager]
 * active even after the user closes/swipes the app away from Recents, without requiring
 * external Cloud Functions. Stopped automatically on logout.
 */
class HostelFixSyncService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        promoteToForeground()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        promoteToForeground()

        val userId = intent?.getStringExtra(EXTRA_USER_ID)?.ifBlank { null }
            ?: FirebaseAuth.getInstance().currentUser?.uid

        if (userId.isNullOrBlank()) {
            stopSelf()
            return START_NOT_STICKY
        }

        NotificationSyncManager.startListening(applicationContext, userId)
        return START_STICKY
    }

    private fun promoteToForeground() {
        val notification = buildOngoingNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                SYNC_NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            startForeground(SYNC_NOTIFICATION_ID, notification)
        }
    }

    private fun buildOngoingNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, HostelFixApp.SYNC_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("HostelFix Alerts Active")
            .setContentText("Listening for complaint updates in real time")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .setSilent(true)
            .setContentIntent(pendingIntent)
            .build()
    }

    companion object {
        private const val EXTRA_USER_ID = "extra_user_id"
        private const val SYNC_NOTIFICATION_ID = 4201

        fun start(context: Context, userId: String) {
            if (userId.isBlank()) return
            val intent = Intent(context.applicationContext, HostelFixSyncService::class.java).apply {
                putExtra(EXTRA_USER_ID, userId)
            }
            try {
                ContextCompat.startForegroundService(context.applicationContext, intent)
            } catch (_: Exception) {
                // Ignore if OS restricts foreground start from background state
            }
        }

        fun stop(context: Context) {
            try {
                context.applicationContext.stopService(
                    Intent(context.applicationContext, HostelFixSyncService::class.java)
                )
            } catch (_: Exception) { }
        }
    }
}
