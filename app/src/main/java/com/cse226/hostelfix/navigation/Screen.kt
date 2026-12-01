package com.cse226.hostelfix.navigation

/**
 * Sealed hierarchy of application navigation destinations.
 */
sealed class Screen(val route: String) {
    // Splash
    data object Splash : Screen("splash")

    // Auth routes
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object ForgotPassword : Screen("forgot_password")

    // Student routes
    data object StudentDashboard : Screen("student_dashboard")
    data object SubmitComplaint : Screen("submit_complaint")
    data object ComplaintTracking : Screen("complaint_tracking/{complaintId}") {
        fun createRoute(complaintId: String): String = "complaint_tracking/$complaintId"
    }
    data object StudentHistory : Screen("student_history")

    // Notifications
    data object Notifications : Screen("notifications")

    // Admin routes
    data object AdminDashboard : Screen("admin_dashboard")
    data object AdminHistory : Screen("admin_history")
    data object AdminComplaintDetail : Screen("admin_complaint_detail/{complaintId}") {
        fun createRoute(complaintId: String): String = "admin_complaint_detail/$complaintId"
    }

    // Warden routes
    data object WardenDashboard : Screen("warden_dashboard")
    data object WardenHistory : Screen("warden_history")
    data object WardenComplaintDetail : Screen("warden_complaint_detail/{complaintId}") {
        fun createRoute(complaintId: String): String = "warden_complaint_detail/$complaintId"
    }

    // Profile & Common
    data object Profile : Screen("profile")
}
