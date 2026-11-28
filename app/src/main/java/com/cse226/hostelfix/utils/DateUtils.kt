package com.cse226.hostelfix.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateUtils {
    private val friendlyFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    private val shortDateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    fun formatDateTime(timestamp: Long): String {
        if (timestamp <= 0) return "--"
        return friendlyFormat.format(Date(timestamp))
    }

    fun formatShortDate(timestamp: Long): String {
        if (timestamp <= 0) return "--"
        return shortDateFormat.format(Date(timestamp))
    }
}
