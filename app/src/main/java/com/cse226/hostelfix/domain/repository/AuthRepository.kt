package com.cse226.hostelfix.domain.repository

import com.cse226.hostelfix.data.model.User
import com.cse226.hostelfix.domain.model.Resource
import kotlinx.coroutines.flow.Flow

/**
 * Authentication and User Profile Repository interface.
 */
interface AuthRepository {
    val currentUserId: String?

    fun login(email: String, password: String): Flow<Resource<User>>

    fun registerStudent(
        email: String,
        password: String,
        fullName: String,
        phoneNumber: String,
        hostelName: String,
        blockNumber: String,
        roomNumber: String
    ): Flow<Resource<User>>

    fun sendPasswordReset(email: String): Flow<Resource<Unit>>

    fun logout()

    suspend fun getCurrentUser(): User?

    fun getCurrentUserFlow(): Flow<User?>

    suspend fun updateFcmToken(token: String)
}
