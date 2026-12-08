/*
 * Luna - Unified Music Application (GPL-3.0)
 * DeepL-backed translator. The key is user-provided (runtime DataStore) so no
 * secret is ever embedded in source. Network calls are validated defensively.
 */
package com.luna.music.lyrics.translate

import com.luna.music.common.result.LunaError
import com.luna.music.common.result.LunaResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * Minimal DeepL REST client. Uses the free endpoint by default; pass a pro key
 * to switch to api.deepl.com. Only invoked when the user has supplied a key.
 */
class DeepLTranslator(
    private val apiKey: () -> String, // lazily resolved from user settings
    private val usePro: Boolean = false,
    private val client: OkHttpClient = OkHttpClient(),
) : Translator {
    override val id: String = "deepl"

    override suspend fun translate(
        text: String,
        targetLanguage: String,
        sourceLanguage: String?,
    ): LunaResult<String> {
        val key = apiKey()
        if (key.isBlank()) return LunaResult.Failure(LunaError.authRequired("DeepL API key not set"))
        return withContext(Dispatchers.IO) {
            try {
                val base = if (usePro) "https://api.deepl.com/v2/translate" else "https://api-free.deepl.com/v2/translate"
                val body =
                    buildString {
                        append("text=")
                        append(text.encodeToByteArray().let { java.net.URLEncoder.encode(String(it), "UTF-8") })
                        append("&target_lang=")
                        append(targetLanguage)
                        sourceLanguage?.let { append("&source_lang=$it") }
                    }
                val request =
                    Request
                        .Builder()
                        .url(base)
                        .addHeader("Authorization", "DeepL-Auth-Key $key")
                        .post(body.toRequestBody("application/x-www-form-urlencoded".toMediaType()))
                        .build()
                val response = client.newCall(request).execute()
                if (!response.isSuccessful) {
                    return@withContext LunaResult.Failure(LunaError.network("DeepL HTTP ${response.code}"))
                }
                val bodyStr = response.body?.string().orEmpty()
                // Parse "translations":[{"text":"..."}]
                val match = "\"text\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"".toRegex().find(bodyStr)
                val translated = match?.groupValues?.get(1)?.replace("\\n", "\n")?.replace("\\\"", "\"")
                if (translated != null) {
                    LunaResult.Success(translated)
                } else {
                    LunaResult.Failure(LunaError.parse("Could not parse DeepL response"))
                }
            } catch (e: Exception) {
                LunaResult.Failure(LunaError.network(e.message, e))
            }
        }
    }

    companion object {
        val json = Json { ignoreUnknownKeys = true }
    }
}
