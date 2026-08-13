package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.data.local.AppDatabase
import com.example.data.local.BuildDao
import com.example.data.model.BlockCell
import com.example.data.model.BuildLayer
import com.example.data.model.ChatMessage
import com.example.data.model.MaterialItem
import com.example.data.model.MinecraftBuild
import com.example.data.model.SavedBuildEntity
import com.example.data.model.SupportGuide
import com.example.data.remote.GeminiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

class BuildRepository(context: Context) {

    private val db = AppDatabase.getDatabase(context)
    private val buildDao: BuildDao = db.buildDao()
    private val geminiService = GeminiService(context)

    val savedBuildsFlow: Flow<List<MinecraftBuild>> = buildDao.getAllBuilds().map { list ->
        list.mapNotNull { entity ->
            runCatching { parseJsonToBuild(entity.jsonContent) }.getOrNull()
        }
    }

    suspend fun analyzePhoto(uri: Uri, customNotes: String = ""): MinecraftBuild {
        return geminiService.analyzePhotoForBuild(uri, customNotes)
    }

    suspend fun chatWithCraftBot(
        build: MinecraftBuild?,
        history: List<ChatMessage>,
        prompt: String
    ): ChatMessage {
        return geminiService.chatWithCraftBot(build, history, prompt)
    }

    suspend fun saveBuildLocally(build: MinecraftBuild) {
        val json = serializeBuildToJson(build)
        val entity = SavedBuildEntity(
            id = build.id,
            title = build.title,
            description = build.description,
            buildType = build.buildType,
            dimensions = "${build.width}x${build.height}x${build.depth}",
            difficulty = build.difficulty,
            estimatedMinutes = build.estimatedMinutes,
            imageUri = build.imageUri,
            jsonContent = json,
            createdAt = build.createdAt
        )
        buildDao.insertBuild(entity)
    }

    suspend fun deleteBuild(buildId: String) {
        buildDao.deleteBuild(buildId)
    }

    private fun serializeBuildToJson(build: MinecraftBuild): String {
        val root = JSONObject()
        root.put("id", build.id)
        root.put("title", build.title)
        root.put("description", build.description)
        root.put("buildType", build.buildType)
        root.put("width", build.width)
        root.put("height", build.height)
        root.put("depth", build.depth)
        root.put("difficulty", build.difficulty)
        root.put("estimatedMinutes", build.estimatedMinutes)
        root.put("imageUri", build.imageUri ?: "")
        root.put("createdAt", build.createdAt)

        // Materials
        val matsArr = JSONArray()
        for (m in build.materials) {
            val mObj = JSONObject()
            mObj.put("id", m.id)
            mObj.put("name", m.name)
            mObj.put("quantity", m.quantity)
            mObj.put("colorHex", m.colorHex)
            mObj.put("category", m.category)
            mObj.put("survivalGatherTip", m.survivalGatherTip)
            mObj.put("isGathered", m.isGathered)
            matsArr.put(mObj)
        }
        root.put("materials", matsArr)

        // Layers
        val layersArr = JSONArray()
        for (l in build.layers) {
            val lObj = JSONObject()
            lObj.put("layerIndex", l.layerIndex)
            lObj.put("layerName", l.layerName)
            lObj.put("layerNotes", l.layerNotes)

            // Grid
            val gArr = JSONArray()
            for (row in l.grid) {
                val rArr = JSONArray()
                for (cellKey in row) {
                    rArr.put(cellKey)
                }
                gArr.put(rArr)
            }
            lObj.put("grid", gArr)

            // Block legend
            val legendObj = JSONObject()
            for ((key, cell) in l.blockLegend) {
                val cObj = JSONObject()
                cObj.put("key", cell.key)
                cObj.put("name", cell.name)
                cObj.put("colorHex", cell.colorHex)
                cObj.put("isSupportBlock", cell.isSupportBlock)
                cObj.put("isGravityBlock", cell.isGravityBlock)
                legendObj.put(key, cObj)
            }
            lObj.put("blockLegend", legendObj)

            layersArr.put(lObj)
        }
        root.put("layers", layersArr)

        // Support guide
        val sgObj = JSONObject()
        sgObj.put("scaffoldingInstructions", JSONArray(build.supportGuide.scaffoldingInstructions))
        sgObj.put("gravityBlockCautions", JSONArray(build.supportGuide.gravityBlockCautions))
        sgObj.put("survivalSafetyTips", JSONArray(build.supportGuide.survivalSafetyTips))
        root.put("supportGuide", sgObj)

        return root.toString()
    }

    private fun parseJsonToBuild(jsonStr: String): MinecraftBuild {
        val root = JSONObject(jsonStr)

        val id = root.optString("id", "build_0")
        val title = root.optString("title", "Build")
        val description = root.optString("description", "")
        val buildType = root.optString("buildType", "Pixel Art")
        val width = root.optInt("width", 16)
        val height = root.optInt("height", 16)
        val depth = root.optInt("depth", 1)
        val difficulty = root.optString("difficulty", "Easy")
        val estimatedMinutes = root.optInt("estimatedMinutes", 15)
        val imageUri = root.optString("imageUri", "").ifBlank { null }
        val createdAt = root.optLong("createdAt", System.currentTimeMillis())

        // Materials
        val mats = mutableListOf<MaterialItem>()
        val matsArr = root.optJSONArray("materials")
        if (matsArr != null) {
            for (i in 0 until matsArr.length()) {
                val m = matsArr.getJSONObject(i)
                mats.add(
                    MaterialItem(
                        id = m.optString("id", "m_$i"),
                        name = m.optString("name", "Item"),
                        quantity = m.optInt("quantity", 1),
                        colorHex = m.optString("colorHex", "#888888"),
                        category = m.optString("category", "Block"),
                        survivalGatherTip = m.optString("survivalGatherTip", ""),
                        isGathered = m.optBoolean("isGathered", false)
                    )
                )
            }
        }

        // Layers
        val layers = mutableListOf<BuildLayer>()
        val layersArr = root.optJSONArray("layers")
        if (layersArr != null) {
            for (i in 0 until layersArr.length()) {
                val l = layersArr.getJSONObject(i)
                val idx = l.optInt("layerIndex", i + 1)
                val name = l.optString("layerName", "Layer $idx")
                val notes = l.optString("layerNotes", "")

                val grid = mutableListOf<List<String>>()
                val gArr = l.optJSONArray("grid")
                if (gArr != null) {
                    for (r in 0 until gArr.length()) {
                        val rowArr = gArr.getJSONArray(r)
                        val row = mutableListOf<String>()
                        for (c in 0 until rowArr.length()) row.add(rowArr.getString(c))
                        grid.add(row)
                    }
                }

                val legend = mutableMapOf<String, BlockCell>()
                val legendObj = l.optJSONObject("blockLegend")
                if (legendObj != null) {
                    val keys = legendObj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        val cObj = legendObj.getJSONObject(k)
                        legend[k] = BlockCell(
                            key = cObj.optString("key", k),
                            name = cObj.optString("name", "Block"),
                            colorHex = cObj.optString("colorHex", "#888888"),
                            isSupportBlock = cObj.optBoolean("isSupportBlock", false),
                            isGravityBlock = cObj.optBoolean("isGravityBlock", false)
                        )
                    }
                }

                layers.add(
                    BuildLayer(
                        layerIndex = idx,
                        layerName = name,
                        grid = grid,
                        blockLegend = legend,
                        layerNotes = notes
                    )
                )
            }
        }

        // Support guide
        val sgObj = root.optJSONObject("supportGuide")
        val sc = mutableListOf<String>()
        val gr = mutableListOf<String>()
        val sf = mutableListOf<String>()
        if (sgObj != null) {
            val scA = sgObj.optJSONArray("scaffoldingInstructions")
            if (scA != null) for (s in 0 until scA.length()) sc.add(scA.getString(s))
            val grA = sgObj.optJSONArray("gravityBlockCautions")
            if (grA != null) for (g in 0 until grA.length()) gr.add(grA.getString(g))
            val sfA = sgObj.optJSONArray("survivalSafetyTips")
            if (sfA != null) for (sfItem in 0 until sfA.length()) sf.add(sfA.getString(sfItem))
        }

        return MinecraftBuild(
            id = id,
            title = title,
            description = description,
            buildType = buildType,
            width = width,
            height = height,
            depth = depth,
            difficulty = difficulty,
            estimatedMinutes = estimatedMinutes,
            imageUri = imageUri,
            materials = mats,
            layers = layers,
            supportGuide = SupportGuide(sc, gr, sf),
            createdAt = createdAt
        )
    }
}
