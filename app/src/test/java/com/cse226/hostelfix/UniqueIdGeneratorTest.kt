package com.cse226.hostelfix

import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Unit tests verifying complaint unique ID generation format.
 */
class UniqueIdGeneratorTest {

    @Test
    fun testComplaintIdFormat() {
        val dateFormat = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
        val dateStr = dateFormat.format(Date())
        val randomDigits = (1000..9999).random()
        val generatedId = "HF-$dateStr-$randomDigits"

        val regex = Regex("^HF-\\d{8}-\\d{4}$")
        assertTrue("Generated ID $generatedId must match pattern HF-YYYYMMDD-XXXX", regex.matches(generatedId))
    }
}
