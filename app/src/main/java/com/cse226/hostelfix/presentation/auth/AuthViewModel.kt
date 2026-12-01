package com.cse226.hostelfix.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cse226.hostelfix.data.model.UserRole
import com.cse226.hostelfix.data.repository.AuthRepositoryImpl
import com.cse226.hostelfix.domain.model.Resource
import com.cse226.hostelfix.domain.repository.AuthRepository
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * ViewModel managing Authentication states, role checks, and student registration.
 */
class AuthViewModel(
    private val authRepository: AuthRepository = AuthRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        checkCurrentUser()
    }

    private fun checkCurrentUser() {
        viewModelScope.launch {
            val user = authRepository.getCurrentUser()
            if (user != null) {
                _uiState.update { it.copy(currentUser = user, selectedRole = user.getUserRole()) }
                syncFcmToken()
            }
        }
    }

    private fun syncFcmToken() {
        viewModelScope.launch {
            try {
                val token = FirebaseMessaging.getInstance().token.await()
                if (token.isNotBlank()) {
                    authRepository.updateFcmToken(token)
                }
            } catch (_: Exception) {
                // Non-critical if Play Services / network unavailable
            }
        }
    }

    fun selectRole(role: UserRole) {
        _uiState.update { it.copy(selectedRole = role, errorMessage = null) }
    }

    fun login(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter both email and password.") }
            return
        }

        viewModelScope.launch {
            authRepository.login(email, pass).collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
                    }
                    is Resource.Success -> {
                        val user = result.data
                        // Validate user role
                        if (user.getUserRole() != _uiState.value.selectedRole) {
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    errorMessage = "Account role is ${user.role}. Please select the ${user.role.lowercase().replaceFirstChar { c -> c.uppercase() }} tab to login."
                                )
                            }
                        } else {
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    currentUser = user,
                                    errorMessage = null
                                )
                            }
                            syncFcmToken()
                        }
                    }
                    is Resource.Error -> {
                        _uiState.update {
                            it.copy(isLoading = false, errorMessage = result.message)
                        }
                    }
                }
            }
        }
    }

    fun registerStudent(
        fullName: String,
        email: String,
        pass: String,
        phone: String,
        hostel: String,
        block: String,
        room: String
    ) {
        if (fullName.isBlank() || email.isBlank() || pass.isBlank() ||
            phone.isBlank() || hostel.isBlank() || block.isBlank() || room.isBlank()
        ) {
            _uiState.update { it.copy(errorMessage = "All fields are required for registration.") }
            return
        }

        if (pass.length < 6) {
            _uiState.update { it.copy(errorMessage = "Password must be at least 6 characters.") }
            return
        }

        viewModelScope.launch {
            authRepository.registerStudent(
                email = email,
                password = pass,
                fullName = fullName,
                phoneNumber = phone,
                hostelName = hostel,
                blockNumber = block,
                roomNumber = room
            ).collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
                    }
                    is Resource.Success -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                currentUser = result.data,
                                selectedRole = UserRole.STUDENT,
                                errorMessage = null,
                                successMessage = "Registration successful! Welcome to HostelFix."
                            )
                        }
                        syncFcmToken()
                    }
                    is Resource.Error -> {
                        _uiState.update {
                            it.copy(isLoading = false, errorMessage = result.message)
                        }
                    }
                }
            }
        }
    }

    fun sendPasswordReset(email: String) {
        if (email.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter your registered email address.") }
            return
        }

        viewModelScope.launch {
            authRepository.sendPasswordReset(email).collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
                    }
                    is Resource.Success -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isPasswordResetSent = true,
                                successMessage = "Password reset instructions sent to $email."
                            )
                        }
                    }
                    is Resource.Error -> {
                        _uiState.update {
                            it.copy(isLoading = false, errorMessage = result.message)
                        }
                    }
                }
            }
        }
    }

    fun logout() {
        authRepository.logout()
        _uiState.update {
            AuthUiState(currentUser = null)
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
