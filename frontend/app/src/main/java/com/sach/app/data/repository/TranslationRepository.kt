package com.sach.app.data.repository

import com.sach.app.data.remote.SachApi
import com.sach.app.data.remote.TranslationRequest
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Singleton
class TranslationRepository @Inject constructor(
    private val api: SachApi,
) {
    suspend fun translateText(text: String, targetLanguage: String, sourceLanguage: String? = null): Result<String> = withContext(Dispatchers.IO) {
        try {
            val response = api.translateText(
                TranslationRequest(
                    text = text,
                    targetLanguage = targetLanguage,
                    sourceLanguage = sourceLanguage,
                ),
            )
            Result.success(response.translatedText)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
