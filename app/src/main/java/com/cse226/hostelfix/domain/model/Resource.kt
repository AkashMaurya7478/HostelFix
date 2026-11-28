package com.cse226.hostelfix.domain.model

/**
 * Generic wrapper for handling UI states and API/database operations.
 */
sealed class Resource<out T> {
    data class Success<out T>(val data: T) : Resource<T>()
    data class Error(val message: String, val throwable: Throwable? = null) : Resource<Nothing>()
    data object Loading : Resource<Nothing>()
}
