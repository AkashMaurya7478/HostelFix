package com.cse226.hostelfix.presentation.auth

import com.cse226.hostelfix.data.model.User
import com.cse226.hostelfix.data.model.UserRole

/**
 * State representation for Authentication flows.
 */
data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val currentUser: User? = null,
    val selectedRole: UserRole = UserRole.STUDENT,
    val isPasswordResetSent: Boolean = false
)
