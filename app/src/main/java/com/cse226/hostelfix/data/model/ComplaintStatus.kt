package com.cse226.hostelfix.data.model

import androidx.compose.ui.graphics.Color
import com.cse226.hostelfix.presentation.theme.StatusAssigned
import com.cse226.hostelfix.presentation.theme.StatusInProgress
import com.cse226.hostelfix.presentation.theme.StatusPending
import com.cse226.hostelfix.presentation.theme.StatusRejected
import com.cse226.hostelfix.presentation.theme.StatusResolved

/**
 * Six complaint progression statuses.
 */
enum class ComplaintStatus(val displayName: String, val stepOrder: Int) {
    SUBMITTED("Submitted", 1),
    UNDER_REVIEW("Under Review", 2),
    ASSIGNED("Assigned", 3),
    IN_PROGRESS("In Progress", 4),
    RESOLVED("Resolved", 5),
    REJECTED("Rejected", -1);

    val color: Color
        get() = when (this) {
            SUBMITTED -> StatusPending
            UNDER_REVIEW -> Color(0xFFF57C00)
            ASSIGNED -> StatusAssigned
            IN_PROGRESS -> StatusInProgress
            RESOLVED -> StatusResolved
            REJECTED -> StatusRejected
        }

    companion object {
        fun fromString(status: String?): ComplaintStatus {
            return entries.firstOrNull { 
                it.name.equals(status, ignoreCase = true) || it.displayName.equals(status, ignoreCase = true) 
            } ?: SUBMITTED
        }
    }
}
