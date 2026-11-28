package com.cse226.hostelfix.data.model

import com.google.firebase.firestore.IgnoreExtraProperties

/**
 * Feedback entity stored under 'feedback/{feedbackId}'.
 */
@IgnoreExtraProperties
data class Feedback(
    val feedbackId: String = "",
    val complaintId: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val rating: Int = 5,
    val comments: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
