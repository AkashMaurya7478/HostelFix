package com.cse226.hostelfix.domain.usecase

import com.cse226.hostelfix.data.model.AiAnalysisResult
import com.cse226.hostelfix.data.remote.GeminiAiService
import com.cse226.hostelfix.domain.model.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Domain Use Case encapsulating complaint validation and invoking the Gemini AI engine.
 */
class AnalyzeComplaintWithGeminiUseCase(
    private val geminiService: GeminiAiService = GeminiAiService()
) {
    operator fun invoke(title: String, description: String): Flow<Resource<AiAnalysisResult>> {
        if (description.isBlank()) {
            return flow {
                emit(Resource.Error("Please write a description of the problem first before analyzing with AI."))
            }
        }
        return geminiService.analyzeComplaint(title = title.ifBlank { "Hostel Complaint" }, description = description)
    }
}
