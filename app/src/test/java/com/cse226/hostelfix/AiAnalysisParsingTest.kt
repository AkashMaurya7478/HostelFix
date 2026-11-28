package com.cse226.hostelfix

import com.cse226.hostelfix.data.model.ComplaintPriority
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests verifying Gemini AI JSON parsing and schema adherence.
 */
class AiAnalysisParsingTest {

    @Test
    fun testGeminiResponseParsing_ValidJson() {
        val rawAiResponse = """
            {
              "category": "Plumbing",
              "priority": "High",
              "department": "Plumbing Department",
              "summary": "Continuous water leakage in bathroom.",
              "recommendation": "Assign a maintenance worker immediately.",
              "troubleshootingSteps": [
                "Turn off bathroom water valve",
                "Keep electrical appliances away from water"
              ]
            }
        """.trimIndent()

        val jsonObject = JSONObject(rawAiResponse)
        val category = jsonObject.getString("category")
        val priority = jsonObject.getString("priority")
        val department = jsonObject.getString("department")
        val stepsArray = jsonObject.getJSONArray("troubleshootingSteps")

        assertEquals("Plumbing", category)
        assertEquals("High", priority)
        assertEquals(ComplaintPriority.HIGH, ComplaintPriority.fromString(priority))
        assertEquals("Plumbing Department", department)
        assertEquals(2, stepsArray.length())
        assertEquals("Turn off bathroom water valve", stepsArray.getString(0))
    }

    @Test
    fun testGeminiResponseParsing_MarkdownWrappedJson() {
        val markdownWrappedResponse = """
            ```json
            {
              "category": "Electricity",
              "priority": "High",
              "department": "Electrical Department",
              "summary": "Ceiling fan sparking and producing burning smell.",
              "recommendation": "Turn off room power switch immediately.",
              "troubleshootingSteps": [
                "Switch off main room MCB breaker",
                "Do not touch electrical switchboard"
              ]
            }
            ```
        """.trimIndent()

        val cleaned = markdownWrappedResponse
            .replace("```json", "", ignoreCase = true)
            .replace("```", "")
            .trim()

        val jsonObject = JSONObject(cleaned)
        assertEquals("Electricity", jsonObject.getString("category"))
        assertEquals("Electrical Department", jsonObject.getString("department"))
        assertEquals(ComplaintPriority.HIGH, ComplaintPriority.fromString(jsonObject.getString("priority")))
    }

    @Test
    fun testPriorityMapping_Fallback() {
        val unknownPriority = ComplaintPriority.fromString("Urgent")
        assertEquals(ComplaintPriority.MEDIUM, unknownPriority)

        val lowPriority = ComplaintPriority.fromString("Low")
        assertEquals(ComplaintPriority.LOW, lowPriority)
    }
}
