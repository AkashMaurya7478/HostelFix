package com.cse226.hostelfix

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.google.firebase.FirebaseApp

/**
 * HostelFix Application class.
 * Initializes Firebase SDK and sets up Android notification channels for Android 8.0+ (Oreo).
 */
class HostelFixApp : Application() {

    override fun onCreate() {
        super.onCreate()
        instance = this
        // Initialize Firebase
        FirebaseApp.initializeApp(this)
        
        // Setup notification channels
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelName = getString(R.string.default_notification_channel_name)
            val channelDescription = getString(R.string.default_notification_channel_desc)
            val importance = NotificationManager.IMPORTANCE_HIGH

            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                channelName,
                importance
            ).apply {
                description = channelDescription
                enableVibration(true)
                setShowBadge(true)
            }

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager?.createNotificationChannel(channel)
        }
    }

    companion object {
        const val NOTIFICATION_CHANNEL_ID = "hostelfix_updates_channel"
        lateinit var instance: HostelFixApp
            private set
    }
}
