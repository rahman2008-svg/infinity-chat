package com.example.data.api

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
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun getResponse(prompt: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "হ্যালো! আমি ইনফিনিটি চ্যাটের অফিসিয়াল AI অ্যাসিস্ট্যান্ট। পূর্ণ রেসপন্স পেতে অনুগ্রহ করে AI Studio-এর Secrets প্যানেলে আপনার GEMINI_API_KEY সেট করুন।\n\nতবে চিন্তা করবেন না! আমি আপনাকে সাহায্য করতে প্রস্তুত। আপনার ইনফিনিটি চ্যাট অ্যাপটি অফলাইনেও চ্যাটিং, কলিং, স্ট্যাটাস, গ্রুপ ক্রিয়েশন এবং ব্যাকআপ সাপোর্ট করে। ✨"
        }

        try {
            val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"
            
            val partText = JSONObject().put("text", prompt)
            val partsArray = JSONArray().put(partText)
            val contentObj = JSONObject().put("parts", partsArray)
            val contentsArray = JSONArray().put(contentObj)
            
            val requestBodyJson = JSONObject()
                .put("contents", contentsArray)
                .put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", "You are Infinity AI, the official virtual assistant of Infinity Chat. You should be friendly, supportive, and reply in fluent and beautiful Bengali (or English if requested). Keep responses concise and engaging."))))

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = requestBodyJson.toString().toRequestBody(mediaType)

            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext "অ্যাক্সেস ইরর: ${response.code}. দয়া করে আপনার এপিআই কি সঠিক কিনা তা পরীক্ষা করে নিন।"
                }
                val bodyString = response.body?.string() ?: return@withContext "খালি রেসপন্স এসেছে।"
                val jsonResponse = JSONObject(bodyString)
                val candidates = jsonResponse.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val candidate = candidates.getJSONObject(0)
                    val content = candidate.optJSONObject("content")
                    val parts = content?.optJSONArray("parts")
                    if (parts != null && parts.length() > 0) {
                        return@withContext parts.getJSONObject(0).optString("text", "দুঃখিত, কোনো উত্তর জেনারেট করা সম্ভব হয়নি।")
                    }
                }
                return@withContext "রেসপন্স পার্স করা সম্ভব হয়নি।"
            }
        } catch (e: Exception) {
            Log.e("GeminiClient", "API Error", e)
            return@withContext "সংযোগ ত্রুটি: ${e.localizedMessage}। দয়া করে আপনার নেটওয়ার্ক কানেকশনটি চেক করুন।"
        }
    }
}
