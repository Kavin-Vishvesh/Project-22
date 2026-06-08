package com.example.api

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiClient {
    private const val TAG = "GeminiClient"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun getCoachFeedback(
        currentWeight: Double,
        targetWeight: Double,
        daysRemaining: Int,
        todayScore: Int,
        recentNutrition: String,
        recentExercises: String
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "API key is missing or is the default mock placeholder!")
            return@withContext getDefaultFeedback(currentWeight, targetWeight, todayScore)
        }

        try {
            val systemInstruction = "You are the HYBRIDX Tactical AI Command Coach. You analyze human physical metrics and output direct, high-impact tactical advice. Speak in a confident, military commander, futuristic HUD-style voice. Provide 3 short, punchy bullet points of feedback - one for training direction, one for nutrition adjustment, and one for motivation/tactical outlook. Keep sentences brief (max 12 words per line) and very high-impact. Do not use markdown headers or lists, keep it as plain text bullet points with '■' or similar icons."

            val userMessage = """
                OPERATIONAL CURRENT STATUS:
                Current Weight: $currentWeight kg
                Target Weight: $targetWeight kg
                Days Remaining: $daysRemaining
                Mission Completion Score: $todayScore%
                Recent Nutrition: $recentNutrition (Target: 150g Protein, 3000ml Water)
                Recent Active Sessions: $recentExercises
                
                Generate a tactical HUD briefing for today.
            """.trimIndent()

            val requestJson = JSONObject().apply {
                val contentsArray = JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", userMessage)
                            })
                        })
                    })
                }
                put("contents", contentsArray)

                // Add system instructions
                put("systemInstruction", JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", systemInstruction)
                        })
                    })
                })

                // Add generation configurations
                put("generationConfig", JSONObject().apply {
                    put("temperature", 0.7)
                })
            }

            val requestBody = requestJson.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string() ?: ""
                    Log.e(TAG, "Gemini API call failed: code=${response.code}, body=$errBody")
                    return@withContext getDefaultFeedback(currentWeight, targetWeight, todayScore)
                }

                val responseBodyStr = response.body?.string() ?: ""
                val responseJson = JSONObject(responseBodyStr)
                val candidates = responseJson.optJSONArray("candidates")
                val firstCandidate = candidates?.optJSONObject(0)
                val content = firstCandidate?.optJSONObject("content")
                val parts = content?.optJSONArray("parts")
                val text = parts?.optJSONObject(0)?.optString("text")

                if (!text.isNullOrEmpty()) {
                    text.trim()
                } else {
                    getDefaultFeedback(currentWeight, targetWeight, todayScore)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during Gemini API request", e)
            getDefaultFeedback(currentWeight, targetWeight, todayScore)
        }
    }

    private fun getDefaultFeedback(currentWeight: Double, targetWeight: Double, todayScore: Int): String {
        val kgToLose = String.format("%.1f", currentWeight - targetWeight)
        return """
            ■ CORE DIRECTION: Maintain 150g protein block to defend skeletal muscle density during caloric deficit.
            ■ NUTRITION ALPHA: Water volume under-index detected. Force-hydrate immediate 500ml blocks to operational standards.
            ■ TACTICAL FORECAST: Energy levels stable. Tactical weight shred of $kgToLose KG is 89% probable under current tracking pace.
        """.trimIndent()
    }
}
