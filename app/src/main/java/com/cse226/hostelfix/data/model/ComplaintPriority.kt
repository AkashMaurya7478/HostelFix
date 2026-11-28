package com.cse226.hostelfix.data.model

import androidx.compose.ui.graphics.Color
import com.cse226.hostelfix.presentation.theme.PriorityHigh
import com.cse226.hostelfix.presentation.theme.PriorityLow
import com.cse226.hostelfix.presentation.theme.PriorityMedium

/**
 * Complaint urgency levels.
 */
enum class ComplaintPriority(val displayName: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High");

    val color: Color
        get() = when (this) {
            LOW -> PriorityLow
            MEDIUM -> PriorityMedium
            HIGH -> PriorityHigh
        }

    companion object {
        fun fromString(priority: String?): ComplaintPriority {
            return entries.firstOrNull {
                it.name.equals(priority, ignoreCase = true) || it.displayName.equals(priority, ignoreCase = true)
            } ?: MEDIUM
        }
    }
}
