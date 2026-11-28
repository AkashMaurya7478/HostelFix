package com.cse226.hostelfix.data.model

/**
 * Roles supported in the HostelFix platform.
 */
enum class UserRole {
    STUDENT,
    ADMIN,
    WARDEN;

    companion object {
        fun fromString(role: String?): UserRole {
            return entries.firstOrNull { it.name.equals(role, ignoreCase = true) } ?: STUDENT
        }
    }
}
