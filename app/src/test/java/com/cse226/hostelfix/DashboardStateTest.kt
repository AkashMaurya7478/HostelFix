package com.cse226.hostelfix

import com.cse226.hostelfix.data.model.Complaint
import com.cse226.hostelfix.data.model.ComplaintStatus
import com.cse226.hostelfix.data.model.NotificationItem
import com.cse226.hostelfix.presentation.admin.AdminUiState
import com.cse226.hostelfix.presentation.notification.NotificationUiState
import com.cse226.hostelfix.presentation.student.StudentUiState
import com.cse226.hostelfix.presentation.warden.WardenUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests verifying resolved complaints are excluded from active home lists and moved to history,
 * and notification unread counts react accurately to read-state updates.
 */
class DashboardStateTest {

    private val sampleComplaints = listOf(
        Complaint(complaintId = "HF-1", title = "Broken Fan", status = ComplaintStatus.SUBMITTED.displayName),
        Complaint(complaintId = "HF-2", title = "Leaking Tap", status = ComplaintStatus.IN_PROGRESS.displayName),
        Complaint(complaintId = "HF-3", title = "Fixed Light", status = ComplaintStatus.RESOLVED.displayName)
    )

    @Test
    fun studentUiState_separatesActiveAndResolvedComplaints() {
        val state = StudentUiState(complaints = sampleComplaints)

        assertEquals(3, state.totalCount)
        assertEquals(1, state.resolvedCount)
        assertEquals(2, state.activeComplaints.size)
        assertEquals(1, state.resolvedComplaints.size)
        assertEquals("HF-3", state.resolvedComplaints.first().complaintId)
        assertTrue(state.filteredComplaints.none { it.getComplaintStatus() == ComplaintStatus.RESOLVED })
    }

    @Test
    fun adminUiState_excludesResolvedFromHomeFilteredList() {
        val state = AdminUiState(complaints = sampleComplaints)

        assertEquals(2, state.activeComplaints.size)
        assertEquals(1, state.resolvedComplaints.size)
        assertTrue(state.filteredComplaints.none { it.getComplaintStatus() == ComplaintStatus.RESOLVED })
    }

    @Test
    fun wardenUiState_excludesResolvedFromHomeFilteredList() {
        val state = WardenUiState(complaints = sampleComplaints)

        assertEquals(2, state.activeComplaints.size)
        assertEquals(1, state.resolvedComplaints.size)
        assertTrue(state.filteredComplaints.none { it.getComplaintStatus() == ComplaintStatus.RESOLVED })
    }

    @Test
    fun notificationUiState_countsUnreadNotifications() {
        val notifications = listOf(
            NotificationItem(notificationId = "n1", isRead = false),
            NotificationItem(notificationId = "n2", isRead = true),
            NotificationItem(notificationId = "n3", isRead = false)
        )
        val state = NotificationUiState(notifications = notifications)
        assertEquals(2, state.unreadCount)

        val allReadState = NotificationUiState(notifications = notifications.map { it.copy(isRead = true) })
        assertEquals(0, allReadState.unreadCount)
    }
}
