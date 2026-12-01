package com.cse226.hostelfix.presentation.notification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cse226.hostelfix.data.repository.NotificationRepositoryImpl
import com.cse226.hostelfix.domain.model.Resource
import com.cse226.hostelfix.domain.repository.NotificationRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel managing real-time notifications, unread counts, and read status updates.
 */
class NotificationViewModel(
    private val notificationRepository: NotificationRepository = NotificationRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationUiState())
    val uiState: StateFlow<NotificationUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    fun loadNotifications(userId: String) {
        if (userId.isBlank()) return
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            notificationRepository.getNotificationsForUser(userId).collect { list ->
                _uiState.update { it.copy(isLoading = false, notifications = list) }
            }
        }
    }

    fun markAsRead(notificationId: String) {
        if (notificationId.isBlank()) return
        // Optimistically update UI immediately while Firestore commits
        _uiState.update { state ->
            state.copy(
                notifications = state.notifications.map { item ->
                    if (item.notificationId == notificationId) item.copy(isRead = true) else item
                },
                errorMessage = null
            )
        }
        viewModelScope.launch {
            notificationRepository.markAsRead(notificationId).collect { result ->
                if (result is Resource.Error) {
                    _uiState.update { it.copy(errorMessage = result.message) }
                }
            }
        }
    }

    fun markAllAsRead(userId: String) {
        if (userId.isBlank()) return
        // Optimistically update UI immediately while Firestore commits
        _uiState.update { state ->
            state.copy(
                notifications = state.notifications.map { it.copy(isRead = true) },
                errorMessage = null
            )
        }
        viewModelScope.launch {
            notificationRepository.markAllAsRead(userId).collect { result ->
                if (result is Resource.Error) {
                    _uiState.update { it.copy(errorMessage = result.message) }
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
