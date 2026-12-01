package com.cse226.hostelfix.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cse226.hostelfix.data.model.User
import com.cse226.hostelfix.data.repository.AuthRepositoryImpl
import com.cse226.hostelfix.domain.model.Resource
import com.cse226.hostelfix.domain.repository.AuthRepository
import com.cse226.hostelfix.utils.Constants
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class ProfileUiState(
    val isLoading: Boolean = false,
    val isUpdating: Boolean = false,
    val user: User? = null,
    val isDarkMode: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
)

class ProfileViewModel(
    private val authRepository: AuthRepository = AuthRepositoryImpl(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadUserProfile()
    }

    fun syncUser(authUser: User?) {
        if (authUser != null) {
            _uiState.update { it.copy(user = authUser, isLoading = false, errorMessage = null) }
        } else if (com.google.firebase.auth.FirebaseAuth.getInstance().currentUser == null) {
            _uiState.update { it.copy(user = null, isLoading = false) }
            return
        }
        loadUserProfile()
    }

    fun loadUserProfile() {
        viewModelScope.launch {
            if (_uiState.value.user == null) {
                _uiState.update { it.copy(isLoading = true) }
            }
            val user = authRepository.getCurrentUser()
            _uiState.update { it.copy(isLoading = false, user = user ?: it.user) }
        }
    }

    fun updateProfile(
        fullName: String,
        phone: String,
        hostel: String,
        block: String,
        room: String
    ) {
        val uid = _uiState.value.user?.userId?.ifBlank { null }
            ?: com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
            ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isUpdating = true, errorMessage = null) }
            try {
                firestore.collection(Constants.COLLECTION_USERS)
                    .document(uid)
                    .update(
                        mapOf(
                            "fullName" to fullName.trim(),
                            "phoneNumber" to phone.trim(),
                            "hostelName" to hostel.trim(),
                            "blockNumber" to block.trim(),
                            "roomNumber" to room.trim()
                        )
                    ).await()

                val updatedUser = authRepository.getCurrentUser()
                _uiState.update {
                    it.copy(
                        isUpdating = false,
                        user = updatedUser,
                        successMessage = "Profile details updated successfully."
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isUpdating = false, errorMessage = e.localizedMessage ?: "Failed to update profile.")
                }
            }
        }
    }

    fun toggleDarkMode(enabled: Boolean) {
        _uiState.update { it.copy(isDarkMode = enabled) }
    }

    fun clearMessages() {
        _uiState.update { it.copy(successMessage = null, errorMessage = null) }
    }
}
