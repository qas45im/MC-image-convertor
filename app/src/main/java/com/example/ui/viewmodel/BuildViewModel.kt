package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ChatMessage
import com.example.data.model.ChatSender
import com.example.data.model.MinecraftBuild
import com.example.data.model.SampleBuilds
import com.example.data.repository.BuildRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface AnalysisState {
    object Idle : AnalysisState
    data class Loading(val message: String = "Analyzing image...") : AnalysisState
    data class Success(val build: MinecraftBuild) : AnalysisState
    data class Error(val message: String) : AnalysisState
}

class BuildViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = BuildRepository(application)

    val savedBuilds: StateFlow<List<MinecraftBuild>> = repository.savedBuildsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _currentBuild = MutableStateFlow<MinecraftBuild?>(SampleBuilds.diamondSword)
    val currentBuild: StateFlow<MinecraftBuild?> = _currentBuild.asStateFlow()

    private val _analysisState = MutableStateFlow<AnalysisState>(AnalysisState.Idle)
    val analysisState: StateFlow<AnalysisState> = _analysisState.asStateFlow()

    private val _selectedImageUri = MutableStateFlow<Uri?>(null)
    val selectedImageUri: StateFlow<Uri?> = _selectedImageUri.asStateFlow()

    private val _activeLayerIndex = MutableStateFlow<Int>(1)
    val activeLayerIndex: StateFlow<Int> = _activeLayerIndex.asStateFlow()

    private val _gatheredMaterialIds = MutableStateFlow<Set<String>>(emptySet())
    val gatheredMaterialIds: StateFlow<Set<String>> = _gatheredMaterialIds.asStateFlow()

    private val _placedBlockCoords = MutableStateFlow<Set<String>>(emptySet())
    val placedBlockCoords: StateFlow<Set<String>> = _placedBlockCoords.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                id = "welcome_msg",
                sender = ChatSender.ASSISTANT,
                text = "Welcome to CraftBot! I can help you find block replacements, survival crafting recipes, scaffolding tips, or tweak your build designs.",
                suggestedReplies = listOf(
                    "Find block replacements",
                    "How to farm materials in survival?",
                    "Scaffolding safety guide"
                )
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatSending = MutableStateFlow(false)
    val isChatSending: StateFlow<Boolean> = _isChatSending.asStateFlow()

    fun setSelectedImageUri(uri: Uri?) {
        _selectedImageUri.value = uri
        if (uri != null) {
            _analysisState.value = AnalysisState.Idle
        }
    }

    fun selectBuild(build: MinecraftBuild) {
        _currentBuild.value = build
        _activeLayerIndex.value = 1
        _gatheredMaterialIds.value = emptySet()
        _placedBlockCoords.value = emptySet()
    }

    fun analyzeImage(uri: Uri, customNotes: String = "") {
        viewModelScope.launch {
            _analysisState.value = AnalysisState.Loading("Scanning photo with Gemini Vision...")
            try {
                val build = repository.analyzePhoto(uri, customNotes)
                _currentBuild.value = build
                _activeLayerIndex.value = 1
                _analysisState.value = AnalysisState.Success(build)
                repository.saveBuildLocally(build)
            } catch (e: Exception) {
                _analysisState.value = AnalysisState.Error(
                    e.localizedMessage ?: "Failed to analyze photo. Ensure GEMINI_API_KEY is configured."
                )
            }
        }
    }

    fun setActiveLayerIndex(index: Int) {
        val totalLayers = _currentBuild.value?.layers?.size ?: 1
        if (index in 1..totalLayers) {
            _activeLayerIndex.value = index
        }
    }

    fun toggleMaterialGathered(materialId: String) {
        val current = _gatheredMaterialIds.value.toMutableSet()
        if (current.contains(materialId)) {
            current.remove(materialId)
        } else {
            current.add(materialId)
        }
        _gatheredMaterialIds.value = current
    }

    fun toggleBlockPlaced(layerIndex: Int, row: Int, col: Int) {
        val key = "${layerIndex}_${row}_${col}"
        val current = _placedBlockCoords.value.toMutableSet()
        if (current.contains(key)) {
            current.remove(key)
        } else {
            current.add(key)
        }
        _placedBlockCoords.value = current
    }

    fun sendChatMessage(promptText: String) {
        if (promptText.isBlank() || _isChatSending.value) return

        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            sender = ChatSender.USER,
            text = promptText.trim()
        )

        _chatMessages.value = _chatMessages.value + userMsg
        _isChatSending.value = true

        viewModelScope.launch {
            val responseMsg = repository.chatWithCraftBot(
                build = _currentBuild.value,
                history = _chatMessages.value,
                prompt = promptText.trim()
            )
            _chatMessages.value = _chatMessages.value + responseMsg
            _isChatSending.value = false
        }
    }

    fun saveCurrentBuildToLocal() {
        val build = _currentBuild.value ?: return
        viewModelScope.launch {
            repository.saveBuildLocally(build)
        }
    }

    fun deleteSavedBuild(buildId: String) {
        viewModelScope.launch {
            repository.deleteBuild(buildId)
        }
    }
}
