package com.cse226.hostelfix

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.cse226.hostelfix.navigation.HostelFixNavGraph
import com.cse226.hostelfix.presentation.auth.AuthViewModel
import com.cse226.hostelfix.presentation.theme.HostelFixTheme
import com.cse226.hostelfix.utils.NotificationPollWorker
import com.cse226.hostelfix.utils.NotificationSyncManager
import kotlinx.coroutines.launch

/**
 * Single entry Activity for HostelFix.
 * Configures Jetpack Compose theme, requests notification permissions, and mounts the role-based NavGraph.
 */
class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels()

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
        // Permission result handled
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Automatically request notification permissions on Android 13+ (API 33+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        // Start real-time cross-device notification sync for the logged-in user
        // Using CREATED keeps the listener alive even when the app is minimized in the background.
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.CREATED) {
                authViewModel.uiState.collect { state ->
                    val user = state.currentUser
                    if (user != null && user.userId.isNotBlank()) {
                        NotificationSyncManager.startListening(this@MainActivity, user.userId)
                        NotificationPollWorker.schedule(this@MainActivity)
                    } else {
                        NotificationSyncManager.stopListening()
                        NotificationPollWorker.cancel(this@MainActivity)
                    }
                }
            }
        }

        setContent {
            HostelFixTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    HostelFixNavGraph(authViewModel = authViewModel)
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        NotificationSyncManager.stopListening()
    }
}
