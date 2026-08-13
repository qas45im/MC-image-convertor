package com.example.data.remote

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.example.BuildConfig
import com.example.data.model.BlockCell
import com.example.data.model.BuildLayer
import com.example.data.model.ChatMessage
import com.example.data.model.ChatSender
import com.example.data.model.MaterialItem
import com.example.data.model.MinecraftBuild
import com.example.data.model.SupportGuide
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.util.UUID
import java.util.concurrent.TimeUnit

class GeminiService(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    // Gemini REST API endpoint
    private val modelName = "gemini-3.5-flash"
    private val apiUrl = "https://generativelanguage.googleapis.com/v1beta/models/$modelName:generateContent"

    suspend fun analyzePhotoForBuild(
        imageUri: Uri,
        userCustomInstructions: String = ""
    ): MinecraftBuild = withContext(Dispatchers.IO) {
        val apiKey = getApiKey()
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            throw IllegalStateException("GEMINI_API_KEY is not configured in Secrets panel or .env file.")
        }

        val base64Image = uriToBase64(context, imageUri)

        val systemPrompt = """
            You are a Minecraft Master Architect and Pixel Art Blueprint Generator.
            Analyze the provided image and convert it into a precise Minecraft build plan.
            Output ONLY raw JSON (no markdown ticks, no ```json formatting) in the following format:
            {
              "title": "Creative Title of Build",
              "description": "Brief description of the build and visual appearance.",
              "buildType": "Pixel Art" or "3D Structure" or "Statue",
              "width": 12,
              "height": 12,
              "depth": 1,
              "difficulty": "Easy" or "Medium" or "Hard",
              "estimatedMinutes": 20,
              "materials": [
                {
                  "id": "block_id",
                  "name": "Oak Planks",
                  "quantity": 16,
                  "colorHex": "#A27443",
                  "category": "Wood",
                  "survivalGatherTip": "Chop oak trees in forests"
                }
              ],
              "layers": [
                {
                  "layerIndex": 1,
                  "layerName": "Layer 1 (Base)",
                  "grid": [
                    ["O", "O", "A", "A"],
                    ["O", "W", "W", "A"]
                  ],
                  "blockLegend": {
                    "A": { "key": "AIR", "name": "Air", "colorHex": "#00000000" },
                    "O": { "key": "OAK_PLANKS", "name": "Oak Planks", "colorHex": "#A27443" },
                    "W": { "key": "WHITE_WOOL", "name": "White Wool", "colorHex": "#E9ECEC" }
                  },
                  "layerNotes": "Build bottom row first."
                }
              ],
              "supportGuide": {
                "scaffoldingInstructions": ["Step 1: Place temporary dirt pillars...", "Step 2..."],
                "gravityBlockCautions": ["Sand blocks require solid block underneath..."],
                "survivalSafetyTips": ["Place torches on perimeter to prevent mob spawns..."]
              }
            }

            Make sure grid width and height are concise (recommended max 16x16 for clarity and pixel accuracy).
            Ensure colorHex values are realistic hex colors matching Minecraft block colors.
            Additional user notes: $userCustomInstructions
        """.trimIndent()

        val jsonRequest = JSONObject().apply {
            val contentsArray = JSONArray()
            val contentObj = JSONObject()
            val partsArray = JSONArray()

            // Text prompt part
            partsArray.put(JSONObject().put("text", systemPrompt))

            // Image part
            if (!base64Image.isNullOrBlank()) {
                val inlineDataObj = JSONObject().apply {
                    put("mimeType", "image/jpeg")
                    put("data", base64Image)
                }
                partsArray.put(JSONObject().put("inlineData", inlineDataObj))
            }

            contentObj.put("parts", partsArray)
            contentsArray.put(contentObj)
            put("contents", contentsArray)

            // Config for JSON response
            val genConfig = JSONObject().apply {
                put("responseMimeType", "application/json")
                put("temperature", 0.4)
            }
            put("generationConfig", genConfig)
        }

        val request = Request.Builder()
            .url("$apiUrl?key=$apiKey")
            .post(jsonRequest.toString().toRequestBody("application/json".toMediaType()))
            .build()

        val response = client.newCall(request).execute()
        if (!response.isSuccessful) {
            val errBody = response.body?.string() ?: "Unknown API Error"
            throw RuntimeException("Gemini API error ($response.code): $errBody")
        }

        val responseStr = response.body?.string() ?: throw RuntimeException("Empty response from Gemini")
        val parsedJsonText = extractTextFromResponse(responseStr)

        val cleanJson = cleanJsonString(parsedJsonText)
        return@withContext parseBuildFromJson(cleanJson, imageUri.toString())
    }

    suspend fun chatWithCraftBot(
        build: MinecraftBuild?,
        chatHistory: List<ChatMessage>,
        userPrompt: String
    ): ChatMessage = withContext(Dispatchers.IO) {
        val apiKey = getApiKey()
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext ChatMessage(
                id = UUID.randomUUID().toString(),
                sender = ChatSender.ASSISTANT,
                text = "Please configure your GEMINI_API_KEY in AI Studio Secrets panel to use CraftBot."
            )
        }

        val buildContextText = if (build != null) {
            """
                CURRENT MINECRAFT BUILD CONTEXT:
                Title: ${build.title}
                Dimensions: ${build.width}x${build.height}x${build.depth}
                Materials Needed: ${build.materials.joinToString { "${it.quantity}x ${it.name}" }}
                Difficulty: ${build.difficulty}
            """.trimIndent()
        } else {
            "No specific build selected."
        }

        val systemInstructionText = """
            You are CraftBot, an expert Minecraft architect and survival crafting assistant.
            $buildContextText

            Your goals:
            1. Recommend exact block replacements for missing materials (matching visual palette and texture).
            2. Explain where to harvest blocks and how to craft them in Minecraft survival mode.
            3. Help users adjust designs (e.g. scale down, change theme to nether/cyberpunk/gothic, add lighting).
            4. Provide survival scaffolding & safety tips.
            Keep answers clear, encouraging, structured, and easy to read.
        """.trimIndent()

        val jsonRequest = JSONObject().apply {
            put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemInstructionText))))

            val contentsArray = JSONArray()

            // Pass previous conversation turns
            for (msg in chatHistory.takeLast(10)) {
                if (msg.sender == ChatSender.SYSTEM) continue
                val role = if (msg.sender == ChatSender.USER) "user" else "model"
                val partObj = JSONObject().put("parts", JSONArray().put(JSONObject().put("text", msg.text)))
                partObj.put("role", role)
                contentsArray.put(partObj)
            }

            // Current user turn
            val userTurn = JSONObject().apply {
                put("role", "user")
                put("parts", JSONArray().put(JSONObject().put("text", userPrompt)))
            }
            contentsArray.put(userTurn)

            put("contents", contentsArray)

            val genConfig = JSONObject().apply {
                put("temperature", 0.7)
            }
            put("generationConfig", genConfig)
        }

        val request = Request.Builder()
            .url("$apiUrl?key=$apiKey")
            .post(jsonRequest.toString().toRequestBody("application/json".toMediaType()))
            .build()

        try {
            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                val err = response.body?.string() ?: ""
                return@withContext ChatMessage(
                    id = UUID.randomUUID().toString(),
                    sender = ChatSender.ASSISTANT,
                    text = "CraftBot couldn't connect ($response.code). Error: $err"
                )
            }
            val resStr = response.body?.string() ?: ""
            val replyText = extractTextFromResponse(resStr)

            // Extract potential quick actions / suggested replies based on response context
            val suggestions = generateQuickReplies(replyText)

            return@withContext ChatMessage(
                id = UUID.randomUUID().toString(),
                sender = ChatSender.ASSISTANT,
                text = replyText,
                suggestedReplies = suggestions
            )
        } catch (e: Exception) {
            return@withContext ChatMessage(
                id = UUID.randomUUID().toString(),
                sender = ChatSender.ASSISTANT,
                text = "Failed to communicate with CraftBot: ${e.localizedMessage}"
            )
        }
    }

    private fun getApiKey(): String {
        return BuildConfig.GEMINI_API_KEY
    }

    private fun uriToBase64(context: Context, uri: Uri): String? {
        return try {
            val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream) ?: return null
            // Scale bitmap down to max 1024 width/height to optimize memory and API payload
            val scaledBitmap = scaleBitmap(bitmap, 1024)
            val outputStream = ByteArrayOutputStream()
            scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 85, outputStream)
            Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun scaleBitmap(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= maxDimension && height <= maxDimension) return bitmap

        val ratio = width.toFloat() / height.toFloat()
        val targetWidth: Int
        val targetHeight: Int
        if (width > height) {
            targetWidth = maxDimension
            targetHeight = (maxDimension / ratio).toInt()
        } else {
            targetHeight = maxDimension
            targetWidth = (maxDimension * ratio).toInt()
        }
        return Bitmap.createScaledBitmap(bitmap, targetWidth, targetHeight, true)
    }

    private fun extractTextFromResponse(jsonStr: String): String {
        val root = JSONObject(jsonStr)
        val candidates = root.optJSONArray("candidates") ?: return "No response candidate"
        if (candidates.length() == 0) return "Empty response candidate"
        val firstCand = candidates.getJSONObject(0)
        val content = firstCand.optJSONObject("content") ?: return "No content field"
        val parts = content.optJSONArray("parts") ?: return "No parts field"
        if (parts.length() == 0) return "Empty parts field"

        val sb = StringBuilder()
        for (i in 0 until parts.length()) {
            val p = parts.getJSONObject(i)
            sb.append(p.optString("text", ""))
        }
        return sb.toString().ifEmpty { "No text content generated." }
    }

    private fun cleanJsonString(raw: String): String {
        var clean = raw.trim()
        if (clean.startsWith("```json")) {
            clean = clean.removePrefix("```json").trim()
        } else if (clean.startsWith("```")) {
            clean = clean.removePrefix("```").trim()
        }
        if (clean.endsWith("```")) {
            clean = clean.removeSuffix("```").trim()
        }
        return clean
    }

    private fun parseBuildFromJson(jsonText: String, imageUriStr: String): MinecraftBuild {
        val root = JSONObject(jsonText)

        val title = root.optString("title", "Minecraft Photo Build")
        val description = root.optString("description", "Pixel art build generated from photo.")
        val buildType = root.optString("buildType", "Pixel Art")
        val width = root.optInt("width", 16)
        val height = root.optInt("height", 16)
        val depth = root.optInt("depth", 1)
        val difficulty = root.optString("difficulty", "Medium")
        val estimatedMinutes = root.optInt("estimatedMinutes", 25)

        // Parse Materials
        val materialsList = mutableListOf<MaterialItem>()
        val matsArr = root.optJSONArray("materials")
        if (matsArr != null) {
            for (i in 0 until matsArr.length()) {
                val mObj = matsArr.getJSONObject(i)
                materialsList.add(
                    MaterialItem(
                        id = mObj.optString("id", "m_$i"),
                        name = mObj.optString("name", "Block $i"),
                        quantity = mObj.optInt("quantity", 1),
                        colorHex = mObj.optString("colorHex", "#888888"),
                        category = mObj.optString("category", "Building Block"),
                        survivalGatherTip = mObj.optString("survivalGatherTip", "Mine or craft")
                    )
                )
            }
        }

        // Parse Layers
        val layersList = mutableListOf<BuildLayer>()
        val layersArr = root.optJSONArray("layers")
        if (layersArr != null) {
            for (i in 0 until layersArr.length()) {
                val lObj = layersArr.getJSONObject(i)
                val idx = lObj.optInt("layerIndex", i + 1)
                val name = lObj.optString("layerName", "Layer $idx")
                val notes = lObj.optString("layerNotes", "")

                // Parse Grid
                val gridList = mutableListOf<List<String>>()
                val gridArr = lObj.optJSONArray("grid")
                if (gridArr != null) {
                    for (r in 0 until gridArr.length()) {
                        val rowArr = gridArr.getJSONArray(r)
                        val row = mutableListOf<String>()
                        for (c in 0 until rowArr.length()) {
                            row.add(rowArr.getString(c))
                        }
                        gridList.add(row)
                    }
                }

                // Parse Block Legend Map
                val legendMap = mutableMapOf<String, BlockCell>()
                val legendObj = lObj.optJSONObject("blockLegend")
                if (legendObj != null) {
                    val keys = legendObj.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        val cellObj = legendObj.getJSONObject(key)
                        legendMap[key] = BlockCell(
                            key = cellObj.optString("key", key),
                            name = cellObj.optString("name", "Block"),
                            colorHex = cellObj.optString("colorHex", "#888888"),
                            isSupportBlock = cellObj.optBoolean("isSupportBlock", false),
                            isGravityBlock = cellObj.optBoolean("isGravityBlock", false)
                        )
                    }
                }

                layersList.add(
                    BuildLayer(
                        layerIndex = idx,
                        layerName = name,
                        grid = gridList,
                        blockLegend = legendMap,
                        layerNotes = notes
                    )
                )
            }
        }

        // Parse Support Guide
        val supportGuideObj = root.optJSONObject("supportGuide")
        val scaffolding = mutableListOf<String>()
        val gravityCautions = mutableListOf<String>()
        val safety = mutableListOf<String>()

        if (supportGuideObj != null) {
            val scArr = supportGuideObj.optJSONArray("scaffoldingInstructions")
            if (scArr != null) {
                for (s in 0 until scArr.length()) scaffolding.add(scArr.getString(s))
            }
            val grArr = supportGuideObj.optJSONArray("gravityBlockCautions")
            if (grArr != null) {
                for (g in 0 until grArr.length()) gravityCautions.add(grArr.getString(g))
            }
            val sfArr = supportGuideObj.optJSONArray("survivalSafetyTips")
            if (sfArr != null) {
                for (sf in 0 until sfArr.length()) safety.add(sfArr.getString(sf))
            }
        }

        return MinecraftBuild(
            id = "build_" + UUID.randomUUID().toString().take(8),
            title = title,
            description = description,
            buildType = buildType,
            width = width,
            height = height,
            depth = depth,
            difficulty = difficulty,
            estimatedMinutes = estimatedMinutes,
            imageUri = imageUriStr,
            materials = materialsList,
            layers = layersList,
            supportGuide = SupportGuide(
                scaffoldingInstructions = scaffolding.ifEmpty { listOf("Build from base level upwards in survival mode.") },
                gravityBlockCautions = gravityCautions.ifEmpty { listOf("Ensure base blocks are non-gravity blocks.") },
                survivalSafetyTips = safety.ifEmpty { listOf("Keep workspace brightly lit with torches.") }
            )
        )
    }

    private fun generateQuickReplies(assistantText: String): List<String> {
        val text = assistantText.lowercase()
        val list = mutableListOf<String>()
        if (text.contains("substitute") || text.contains("replace") || text.contains("terracotta") || text.contains("wool")) {
            list.add("What are other budget block substitutes?")
        }
        if (text.contains("craft") || text.contains("recipe") || text.contains("smelt")) {
            list.add("How do I farm these ingredients fast?")
        }
        list.add("How to prevent mob spawns?")
        list.add("Show survival scaffolding tips")
        return list.take(3)
    }
}
