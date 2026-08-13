package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

data class MaterialItem(
    val id: String,
    val name: String,
    val quantity: Int,
    val colorHex: String,
    val category: String = "Building Block", // e.g. Terracotta, Concrete, Wood, Glass, Support
    val survivalGatherTip: String = "",
    val isGathered: Boolean = false
)

data class BlockCell(
    val key: String, // e.g. "OAK", "RED_WOOL", "AIR"
    val name: String,
    val colorHex: String,
    val isSupportBlock: Boolean = false,
    val isGravityBlock: Boolean = false
)

data class BuildLayer(
    val layerIndex: Int,
    val layerName: String, // e.g. "Layer 1 (Base)", "Layer 2", "Roof Support"
    val grid: List<List<String>>, // Grid of block keys matching blockLegend
    val blockLegend: Map<String, BlockCell>, // Key -> Block details
    val layerNotes: String = ""
)

data class SupportGuide(
    val scaffoldingInstructions: List<String>,
    val gravityBlockCautions: List<String>,
    val survivalSafetyTips: List<String>
)

data class MinecraftBuild(
    val id: String,
    val title: String,
    val description: String,
    val buildType: String, // "Pixel Art", "3D Structure", "Statue", "House"
    val width: Int,
    val height: Int,
    val depth: Int,
    val difficulty: String, // "Easy", "Medium", "Hard", "Master"
    val estimatedMinutes: Int,
    val imageUri: String? = null,
    val materials: List<MaterialItem>,
    val layers: List<BuildLayer>,
    val supportGuide: SupportGuide,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_builds")
data class SavedBuildEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val buildType: String,
    val dimensions: String, // "16x16x1"
    val difficulty: String,
    val estimatedMinutes: Int,
    val imageUri: String?,
    val jsonContent: String, // Serialized MinecraftBuild
    val createdAt: Long = System.currentTimeMillis()
)

data class ChatMessage(
    val id: String,
    val sender: ChatSender,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val suggestedReplies: List<String> = emptyList()
)

enum class ChatSender {
    USER, ASSISTANT, SYSTEM
}
