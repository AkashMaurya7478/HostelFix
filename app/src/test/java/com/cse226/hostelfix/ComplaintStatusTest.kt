package com.cse226.hostelfix

import com.cse226.hostelfix.data.model.ComplaintStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests verifying complaint status progression orders and mapping.
 */
class ComplaintStatusTest {

    @Test
    fun testStatusProgressionOrder() {
        val submitted = ComplaintStatus.SUBMITTED
        val underReview = ComplaintStatus.UNDER_REVIEW
        val assigned = ComplaintStatus.ASSIGNED
        val inProgress = ComplaintStatus.IN_PROGRESS
        val resolved = ComplaintStatus.RESOLVED

        assertTrue(submitted.stepOrder < underReview.stepOrder)
        assertTrue(underReview.stepOrder < assigned.stepOrder)
        assertTrue(assigned.stepOrder < inProgress.stepOrder)
        assertTrue(inProgress.stepOrder < resolved.stepOrder)
    }

    @Test
    fun testStatusFromString() {
        assertEquals(ComplaintStatus.SUBMITTED, ComplaintStatus.fromString("Submitted"))
        assertEquals(ComplaintStatus.UNDER_REVIEW, ComplaintStatus.fromString("Under Review"))
        assertEquals(ComplaintStatus.IN_PROGRESS, ComplaintStatus.fromString("In Progress"))
        assertEquals(ComplaintStatus.RESOLVED, ComplaintStatus.fromString("Resolved"))
        assertEquals(ComplaintStatus.REJECTED, ComplaintStatus.fromString("Rejected"))
        assertEquals(ComplaintStatus.SUBMITTED, ComplaintStatus.fromString("Unknown"))
    }
}
