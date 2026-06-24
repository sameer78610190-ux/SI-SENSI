package com.example.data

import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// --- Gemini Request/Response Data Classes for Moshi ---

data class GeminiRequest(
    @Json(name = "contents") val contents: List<GeminiContent>,
    @Json(name = "generationConfig") val generationConfig: GeminiGenerationConfig? = null
)

data class GeminiContent(
    @Json(name = "parts") val parts: List<GeminiPart>
)

data class GeminiPart(
    @Json(name = "text") val text: String
)

data class GeminiGenerationConfig(
    @Json(name = "temperature") val temperature: Float? = null,
    @Json(name = "responseMimeType") val responseMimeType: String? = null
)

data class GeminiResponse(
    @Json(name = "candidates") val candidates: List<GeminiCandidate>?
)

data class GeminiCandidate(
    @Json(name = "content") val content: GeminiContent?
)

// --- Parsed recommendation structure ---
data class SensitivityRecommendation(
    val general: Int,
    val redDot: Int,
    val scope2x: Int,
    val scope4x: Int,
    val sniperScope: Int,
    val freeLook: Int,
    val dpi: Int,
    val reasoning: String
)

// --- Retrofit Service ---
interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val apiService: GeminiApiService by lazy {
        retrofit.create(GeminiApiService::class.java)
    }

    suspend fun getSensitivityRecommendation(
        deviceBrandModel: String,
        ramGb: String,
        playStyle: String,
        focusCategory: String
    ): SensitivityRecommendation {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // Fallback mock recommendation if API key is missing
            return getFallbackRecommendation(playStyle, focusCategory)
        }

        val prompt = """
            You are a Free Fire esports expert coach. Generate optimized custom sensitivity settings, recommended DPI, and professional tips for a player with these specs:
            - Device model: $deviceBrandModel
            - RAM: $ramGb GB
            - Play Style: $playStyle
            - Preferred Mode/Shot Category: $focusCategory

            Provide the sensitivity values and gaming tips in the following raw JSON format EXACTLY:
            {
              "general": 95,
              "redDot": 90,
              "scope2x": 85,
              "scope4x": 80,
              "sniperScope": 50,
              "freeLook": 75,
              "dpi": 440,
              "reasoning": "A paragraph explaining recommended Fire Button size (e.g. 50%), drag headshot angle, and tips for this specific setup."
            }

            Do not write markdown block tags like ```json or similar. Just return raw JSON.
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart(text = prompt)))
            ),
            generationConfig = GeminiGenerationConfig(
                temperature = 0.5f,
                responseMimeType = "application/json"
            )
        )

        return try {
            val response = apiService.generateContent(apiKey, request)
            val jsonText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (jsonText != null) {
                // Parse response with Moshi
                val adapter = moshi.adapter(SensitivityRecommendation::class.java)
                adapter.fromJson(jsonText) ?: getFallbackRecommendation(playStyle, focusCategory)
            } else {
                getFallbackRecommendation(playStyle, focusCategory)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            getFallbackRecommendation(playStyle, focusCategory)
        }
    }

    private fun getFallbackRecommendation(playStyle: String, focusCategory: String): SensitivityRecommendation {
        // High-quality contextual fallback
        val isSniper = playStyle.contains("Sniper", ignoreCase = true) || focusCategory.contains("Sniper", ignoreCase = true)
        val isRush = playStyle.contains("Rush", ignoreCase = true) || focusCategory.contains("Rush", ignoreCase = true)

        return SensitivityRecommendation(
            general = if (isRush) 98 else 92,
            redDot = if (isRush) 95 else 88,
            scope2x = 90,
            scope4x = 85,
            sniperScope = if (isSniper) 65 else 45,
            freeLook = 75,
            dpi = if (isRush) 480 else 420,
            reasoning = "Because you play $playStyle ($focusCategory), we recommend a Fire Button size of ${if (isRush) "48%" else "55%"} positioned low on the HUD. This increases the screen real estate for drag motion, enabling easier one-tap and drag headshots. DPI can be increased to enhance horizontal swipe speed."
        )
    }
}
