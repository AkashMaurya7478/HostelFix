package com.cse226.hostelfix.data.model

import com.google.firebase.firestore.IgnoreExtraProperties

/**
 * User data model stored in Firestore under 'users/{userId}'.
 */
@IgnoreExtraProperties
data class User(
    val userId: String = "",
    val email: String = "",
    val emailId: String = "",
    val fullName: String = "",
    val role: String = UserRole.STUDENT.name,
    val phoneNumber: String = "",
    val hostelName: String = "",
    val blockNumber: String = "",
    val roomNumber: String = "",
    val fcmToken: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    fun getUserRole(): UserRole = UserRole.fromString(role)
    fun getEffectiveEmail(): String = email.ifBlank { emailId }
}
