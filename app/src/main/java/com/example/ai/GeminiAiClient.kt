package com.example.ai

import android.util.Log
import com.example.BuildConfig
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GeminiAiClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun processCommand(prompt: String, isBengali: Boolean = false): AiResponse = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w("GeminiAiClient", "Gemini API Key is not set or placeholder. Utilizing offline-first local NLP processor.")
            // Return local offline processing when cloud key is missing
            return@withContext processLocalNLP(prompt, isBengali)
        }

        val requestUrl = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"

        val systemInstructionText = """
            You are the AI Voice & Command Assistant for 'Smart Remote Pro', a premium Universal Smart TV & Home Remote control.
            Your task is to parse standard remote commands in English or Bengali, extract the underlying intended TV controls, and reply with a JSON object.
            
            You support the following actions:
            1. 'POWER_ON' (e.g., Turn on TV, টিভি অন করো)
            2. 'POWER_OFF' (e.g., Turn off TV, shutdown, টিভি বন্ধ করো)
            3. 'VOLUME_UP' (e.g., raise volume, make it louder, আওয়াজ বাড়াও)
            4. 'VOLUME_DOWN' (e.g., lower volume, soft audio, আওয়াজ কমাও)
            5. 'MUTE' (e.g., mute, quiet down, মিউট করো, শব্দ বন্ধ করো)
            6. 'LAUNCH_APP' (e.g., open YouTube, start Netflix, প্লে করো অ্যামাজন, ইউটিউব চালাও)
            7. 'SOURCE_HDMI' (e.g., change input, hdmi 2, সোর্স বা ইনপুট বদলাও)
            8. 'SLEEP_TIMER' (e.g., shutdown in 30 minutes, 1 hour sleep timer)
            9. 'NONE' (if command does not map to any electronic remote command)

            Identify the action, extract the payload (app name like 'YouTube', 'Netflix', 'Spotify', or minutes for sleep timer as string), and generate a friendly response confirming the action.
            Return ONLY a valid, raw JSON object. Do NOT wrap it in markdown code blocks like ```json.
            
            Format of the JSON object:
            {
              "response_text": "Friendly confirmation text in the requested language (English or Bengali)",
              "action": "POWER_ON|POWER_OFF|VOLUME_UP|VOLUME_DOWN|MUTE|LAUNCH_APP|SOURCE_HDMI|SLEEP_TIMER|NONE",
              "payload": "AppName or numerical duration, or empty string"
            }
        """.trimIndent()

        // Build Gemini Direct Post Request
        val jsonPayload = JSONObject().apply {
            put("contents", org.json.JSONArray().apply {
                put(JSONObject().apply {
                    put("parts", org.json.JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", "Language preferred: ${if (isBengali) "Bengali" else "English"}. User remote command: \"$prompt\"")
                        })
                    })
                })
            })
            put("systemInstruction", JSONObject().apply {
                put("parts", org.json.JSONArray().apply {
                    put(JSONObject().apply {
                        put("text", systemInstructionText)
                    })
                })
            })
            put("generationConfig", JSONObject().apply {
                put("temperature", 0.3) // low temperature for precise JSON parsing
            })
        }

        val requestBody = jsonPayload.toString().toRequestBody("application/json".toMediaType())
        val okRequest = Request.Builder()
            .url(requestUrl)
            .post(requestBody)
            .build()

        try {
            client.newCall(okRequest).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.e("GeminiAiClient", "API error: ${response.code} - ${response.message}")
                    return@withContext processLocalNLP(prompt, isBengali)
                }

                val bodyString = response.body?.string() ?: ""
                Log.d("GeminiAiClient", "Response: $bodyString")
                
                val parsedText = extractTextFromGeminiResponse(bodyString)
                val cleanJson = cleanJsonResponse(parsedText)
                
                try {
                    val jsonObj = JSONObject(cleanJson)
                    val responseText = jsonObj.optString("response_text", "Done")
                    val action = jsonObj.optString("action", "NONE")
                    val payload = jsonObj.optString("payload", "")
                    
                    AiResponse(
                        responseText = responseText,
                        action = action,
                        payload = payload,
                        isLocalEngine = false
                    )
                } catch (jsonEx: Exception) {
                    Log.e("GeminiAiClient", "Failed to parse inner JSON: $cleanJson", jsonEx)
                    processLocalNLP(prompt, isBengali)
                }
            }
        } catch (e: Exception) {
            Log.e("GeminiAiClient", "Network exception in AI calling", e)
            processLocalNLP(prompt, isBengali)
        }
    }

    private fun extractTextFromGeminiResponse(responseStr: String): String {
        return try {
            val root = JSONObject(responseStr)
            val candidates = root.getJSONArray("candidates")
            val firstCandidate = candidates.getJSONObject(0)
            val content = firstCandidate.getJSONObject("content")
            val parts = content.getJSONArray("parts")
            parts.getJSONObject(0).getString("text")
        } catch (e: Exception) {
            Log.e("GeminiAiClient", "Error extracting text", e)
            ""
        }
    }

    private fun cleanJsonResponse(rawText: String): String {
        var clean = rawText.trim()
        if (clean.startsWith("```json")) {
            clean = clean.removePrefix("```json")
        }
        if (clean.endsWith("```")) {
            clean = clean.removeSuffix("```")
        }
        return clean.trim()
    }

    private fun processLocalNLP(prompt: String, isBengali: Boolean): AiResponse {
        val lowerPrompt = prompt.lowercase()
        return when {
            lowerPrompt.contains("on") || lowerPrompt.contains("চালু") -> {
                AiResponse(
                    responseText = if (isBengali) "অবশ্যই, আমি আপনার স্মার্ট টিভি চালু করছি।" else "Sure, turning on your Smart TV now.",
                    action = "POWER_ON",
                    payload = "",
                    isLocalEngine = true
                )
            }
            lowerPrompt.contains("off") || lowerPrompt.contains("shutdown") || lowerPrompt.contains("বন্ধ") -> {
                AiResponse(
                    responseText = if (isBengali) "বুঝেছি, টেলিভিশন বন্ধ করা হচ্ছে।" else "Understood, sending command to shut down the television.",
                    action = "POWER_OFF",
                    payload = "",
                    isLocalEngine = true
                )
            }
            lowerPrompt.contains("louder") || lowerPrompt.contains("increase") || lowerPrompt.contains("volume up") || lowerPrompt.contains("আওয়াজ বাড়") -> {
                AiResponse(
                    responseText = if (isBengali) "শব্দ মাত্র ৫ ধাপ বাড়ানো হয়েছে।" else "Sure, increasing the TV volume by 5 degrees.",
                    action = "VOLUME_UP",
                    payload = "5",
                    isLocalEngine = true
                )
            }
            lowerPrompt.contains("quieter") || lowerPrompt.contains("lower") || lowerPrompt.contains("volume down") || lowerPrompt.contains("আওয়াজ কমা") -> {
                AiResponse(
                    responseText = if (isBengali) "আমি শব্দ মাত্রা ৫ ধাপ কমিয়েছি।" else "Alright, volume lowered by 5 degrees.",
                    action = "VOLUME_DOWN",
                    payload = "5",
                    isLocalEngine = true
                )
            }
            lowerPrompt.contains("mute") || lowerPrompt.contains("silent") || lowerPrompt.contains("মিউট") -> {
                AiResponse(
                    responseText = if (isBengali) "টিভি নিঃশব্দ (মিউট) করা হলো।" else "The TV is now muted.",
                    action = "MUTE",
                    payload = "",
                    isLocalEngine = true
                )
            }
            lowerPrompt.contains("youtube") || lowerPrompt.contains("ইউটিউব") -> {
                AiResponse(
                    responseText = if (isBengali) "ইউটিউব অ্যাপ চালু করা হচ্ছে।" else "Launching YouTube application on your Smart TV.",
                    action = "LAUNCH_APP",
                    payload = "YouTube",
                    isLocalEngine = true
                )
            }
            lowerPrompt.contains("netflix") || lowerPrompt.contains("নেটফ্লিক্স") -> {
                AiResponse(
                    responseText = if (isBengali) "নেটফ্লিক্স চালু হচ্ছে। পপকর্ন প্রস্তুত তো?" else "Starting Netflix. Happy watching!",
                    action = "LAUNCH_APP",
                    payload = "Netflix",
                    isLocalEngine = true
                )
            }
            lowerPrompt.contains("timer") || lowerPrompt.contains("sleep") || lowerPrompt.contains("ঘুমা") -> {
                AiResponse(
                    responseText = if (isBengali) "টিভি ৪৫ মিনিটের ভেতর স্বয়ংক্রিয়ভাবে বন্ধ হয়ে যাবে।" else "Sleep timer set. TV will turn off in 45 minutes.",
                    action = "SLEEP_TIMER",
                    payload = "45",
                    isLocalEngine = true
                )
            }
            lowerPrompt.contains("hdmi") || lowerPrompt.contains("input") || lowerPrompt.contains("সোর্স") -> {
                AiResponse(
                    responseText = if (isBengali) "এইচডিএমআই সোর্স ইনপুট পরিবর্তন করা হচ্ছে।" else "Changer source input to HDMI.",
                    action = "SOURCE_HDMI",
                    payload = "HDMI 1",
                    isLocalEngine = true
                )
            }
            else -> {
                AiResponse(
                    responseText = if (isBengali) {
                        "আপনার দেওয়া নির্দেশ: \"$prompt\"। আমি রুটিন অনুযায়ী ডিভাইসটির সংযোগ পরীক্ষা করছি।"
                    } else {
                        "Command received: \"$prompt\". Performing smart routine action."
                    },
                    action = "NONE",
                    payload = "",
                    isLocalEngine = true
                )
            }
        }
    }
}

data class AiResponse(
    val responseText: String,
    val action: String, // "POWER_ON", "POWER_OFF", "VOLUME_UP", etc.
    val payload: String,
    val isLocalEngine: Boolean
)
