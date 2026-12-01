package com.cse226.hostelfix.navigation

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.cse226.hostelfix.data.model.Complaint
import com.cse226.hostelfix.data.model.UserRole
import com.cse226.hostelfix.presentation.admin.AdminComplaintDetailScreen
import com.cse226.hostelfix.presentation.admin.AdminDashboardScreen
import com.cse226.hostelfix.presentation.admin.AdminViewModel
import com.cse226.hostelfix.presentation.auth.AuthViewModel
import com.cse226.hostelfix.presentation.auth.ForgotPasswordScreen
import com.cse226.hostelfix.presentation.auth.LoginScreen
import com.cse226.hostelfix.presentation.auth.RegisterScreen
import com.cse226.hostelfix.presentation.components.ResolvedHistoryScreen
import com.cse226.hostelfix.presentation.notification.NotificationScreen
import com.cse226.hostelfix.presentation.notification.NotificationViewModel
import com.cse226.hostelfix.presentation.profile.ProfileScreen
import com.cse226.hostelfix.presentation.profile.ProfileViewModel
import com.cse226.hostelfix.presentation.splash.SplashScreen
import com.cse226.hostelfix.presentation.student.ComplaintTrackingScreen
import com.cse226.hostelfix.presentation.student.StudentDashboardScreen
import com.cse226.hostelfix.presentation.student.StudentViewModel
import com.cse226.hostelfix.presentation.student.SubmitComplaintScreen
import com.cse226.hostelfix.presentation.warden.WardenComplaintDetailScreen
import com.cse226.hostelfix.presentation.warden.WardenDashboardScreen
import com.cse226.hostelfix.presentation.warden.WardenViewModel

@Composable
fun HostelFixNavGraph(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel,
    studentViewModel: StudentViewModel = viewModel(),
    adminViewModel: AdminViewModel = viewModel(),
    wardenViewModel: WardenViewModel = viewModel(),
    notificationViewModel: NotificationViewModel = viewModel(),
    profileViewModel: ProfileViewModel = viewModel()
) {
    val uiState by authViewModel.uiState.collectAsState()

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        // --- Splash Flow ---
        composable(Screen.Splash.route) {
            SplashScreen(
                viewModel = authViewModel,
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToDashboard = { role ->
                    val destination = when (role) {
                        UserRole.STUDENT -> Screen.StudentDashboard.route
                        UserRole.ADMIN -> Screen.AdminDashboard.route
                        UserRole.WARDEN -> Screen.WardenDashboard.route
                    }
                    navController.navigate(destination) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        // --- Authentication Flow ---
        composable(Screen.Login.route) {
            LoginScreen(
                viewModel = authViewModel,
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                },
                onNavigateToForgotPassword = {
                    navController.navigate(Screen.ForgotPassword.route)
                },
                onLoginSuccess = { role ->
                    val destination = when (role) {
                        UserRole.STUDENT -> Screen.StudentDashboard.route
                        UserRole.ADMIN -> Screen.AdminDashboard.route
                        UserRole.WARDEN -> Screen.WardenDashboard.route
                    }
                    navController.navigate(destination) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                viewModel = authViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onRegistrationSuccess = {
                    navController.navigate(Screen.StudentDashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.ForgotPassword.route) {
            ForgotPasswordScreen(
                viewModel = authViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // --- Student Dashboard & Features ---
        composable(Screen.StudentDashboard.route) {
            StudentDashboardScreen(
                user = uiState.currentUser,
                viewModel = studentViewModel,
                onNavigateToSubmit = {
                    navController.navigate(Screen.SubmitComplaint.route)
                },
                onNavigateToTracking = { complaintId ->
                    navController.navigate(Screen.ComplaintTracking.createRoute(complaintId))
                },
                onNavigateToHistory = {
                    navController.navigate(Screen.StudentHistory.route)
                },
                onNavigateToNotifications = {
                    navController.navigate(Screen.Notifications.route)
                },
                onNavigateToProfile = {
                    navController.navigate(Screen.Profile.route)
                }
            )
        }

        composable(Screen.StudentHistory.route) {
            val studentState by studentViewModel.uiState.collectAsState()
            var complaintToDelete by remember { mutableStateOf<Complaint?>(null) }

            if (complaintToDelete != null) {
                val target = complaintToDelete!!
                AlertDialog(
                    onDismissRequest = { complaintToDelete = null },
                    title = { Text("Delete Complaint", fontWeight = FontWeight.Bold) },
                    text = { Text("Remove complaint #${target.complaintId} from history?") },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                studentViewModel.deleteComplaint(target.complaintId)
                                complaintToDelete = null
                            }
                        ) {
                            Text("Delete", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { complaintToDelete = null }) {
                            Text("Cancel")
                        }
                    }
                )
            }

            ResolvedHistoryScreen(
                resolvedComplaints = studentState.resolvedComplaints,
                isRefreshing = studentState.isRefreshing,
                onRefresh = { studentViewModel.refreshComplaints() },
                onNavigateBack = { navController.popBackStack() },
                onComplaintClick = { complaintId ->
                    navController.navigate(Screen.ComplaintTracking.createRoute(complaintId))
                },
                onDeleteComplaint = { complaint ->
                    complaintToDelete = complaint
                }
            )
        }

        composable(Screen.SubmitComplaint.route) {
            SubmitComplaintScreen(
                user = uiState.currentUser,
                viewModel = studentViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onSubmitSuccess = { newComplaintId ->
                    navController.navigate(Screen.ComplaintTracking.createRoute(newComplaintId)) {
                        popUpTo(Screen.StudentDashboard.route)
                    }
                }
            )
        }

        composable(
            route = Screen.ComplaintTracking.route,
            arguments = listOf(navArgument("complaintId") { type = NavType.StringType })
        ) { backStackEntry ->
            val complaintId = backStackEntry.arguments?.getString("complaintId") ?: ""
            ComplaintTrackingScreen(
                complaintId = complaintId,
                currentUser = uiState.currentUser,
                viewModel = studentViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // --- In-App Notifications ---
        composable(Screen.Notifications.route) {
            NotificationScreen(
                userId = uiState.currentUser?.userId ?: "",
                viewModel = notificationViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToComplaint = { complaintId ->
                    val targetRoute = when (uiState.currentUser?.getUserRole()) {
                        UserRole.ADMIN -> Screen.AdminComplaintDetail.createRoute(complaintId)
                        UserRole.WARDEN -> Screen.WardenComplaintDetail.createRoute(complaintId)
                        else -> Screen.ComplaintTracking.createRoute(complaintId)
                    }
                    navController.navigate(targetRoute)
                }
            )
        }

        // --- Profile Management ---
        composable(Screen.Profile.route) {
            ProfileScreen(
                currentUser = uiState.currentUser,
                viewModel = profileViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // --- Admin Dashboard & Features ---
        composable(Screen.AdminDashboard.route) {
            AdminDashboardScreen(
                user = uiState.currentUser,
                viewModel = adminViewModel,
                onNavigateToDetail = { complaintId ->
                    navController.navigate(Screen.AdminComplaintDetail.createRoute(complaintId))
                },
                onNavigateToHistory = {
                    navController.navigate(Screen.AdminHistory.route)
                },
                onNavigateToNotifications = {
                    navController.navigate(Screen.Notifications.route)
                },
                onNavigateToProfile = {
                    navController.navigate(Screen.Profile.route)
                }
            )
        }

        composable(Screen.AdminHistory.route) {
            val adminState by adminViewModel.uiState.collectAsState()
            ResolvedHistoryScreen(
                resolvedComplaints = adminState.resolvedComplaints,
                isRefreshing = adminState.isRefreshing,
                onRefresh = { adminViewModel.refreshData() },
                onNavigateBack = { navController.popBackStack() },
                onComplaintClick = { complaintId ->
                    navController.navigate(Screen.AdminComplaintDetail.createRoute(complaintId))
                }
            )
        }

        composable(
            route = Screen.AdminComplaintDetail.route,
            arguments = listOf(navArgument("complaintId") { type = NavType.StringType })
        ) { backStackEntry ->
            val complaintId = backStackEntry.arguments?.getString("complaintId") ?: ""
            AdminComplaintDetailScreen(
                complaintId = complaintId,
                currentUser = uiState.currentUser,
                viewModel = adminViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // --- Warden Dashboard & Features ---
        composable(Screen.WardenDashboard.route) {
            WardenDashboardScreen(
                user = uiState.currentUser,
                viewModel = wardenViewModel,
                onNavigateToDetail = { complaintId ->
                    navController.navigate(Screen.WardenComplaintDetail.createRoute(complaintId))
                },
                onNavigateToHistory = {
                    navController.navigate(Screen.WardenHistory.route)
                },
                onNavigateToNotifications = {
                    navController.navigate(Screen.Notifications.route)
                },
                onNavigateToProfile = {
                    navController.navigate(Screen.Profile.route)
                }
            )
        }

        composable(Screen.WardenHistory.route) {
            val wardenState by wardenViewModel.uiState.collectAsState()
            ResolvedHistoryScreen(
                resolvedComplaints = wardenState.resolvedComplaints,
                isRefreshing = wardenState.isRefreshing,
                onRefresh = { wardenViewModel.refreshHostel() },
                onNavigateBack = { navController.popBackStack() },
                onComplaintClick = { complaintId ->
                    navController.navigate(Screen.WardenComplaintDetail.createRoute(complaintId))
                }
            )
        }

        composable(
            route = Screen.WardenComplaintDetail.route,
            arguments = listOf(navArgument("complaintId") { type = NavType.StringType })
        ) { backStackEntry ->
            val complaintId = backStackEntry.arguments?.getString("complaintId") ?: ""
            WardenComplaintDetailScreen(
                complaintId = complaintId,
                currentUser = uiState.currentUser,
                viewModel = wardenViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
