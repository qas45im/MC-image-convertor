package com.example.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.BuildViewModel

enum class NavigationTab {
    BLUEPRINT, MATERIALS, SUPPORT, CHAT, BUILDS, SCAN
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(
    viewModel: BuildViewModel,
    modifier: Modifier = Modifier
) {
    val currentBuild by viewModel.currentBuild.collectAsState()
    val savedBuilds by viewModel.savedBuilds.collectAsState()
    val activeLayerIndex by viewModel.activeLayerIndex.collectAsState()
    val gatheredMaterialIds by viewModel.gatheredMaterialIds.collectAsState()
    val placedBlockCoords by viewModel.placedBlockCoords.collectAsState()
    val selectedImageUri by viewModel.selectedImageUri.collectAsState()
    val analysisState by viewModel.analysisState.collectAsState()
    val chatMessages by viewModel.chatMessages.collectAsState()
    val isChatSending by viewModel.isChatSending.collectAsState()

    var activeTab by remember { mutableStateOf(NavigationTab.BLUEPRINT) }

    Scaffold(
        topBar = {
            // Sleek Header
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.GridView,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(8.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = "BlockCraft Vision",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Project: ${currentBuild?.title ?: "Sunset Peaks"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "User Profile",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
            }
        },
        bottomBar = {
            // Sleek Navigation Bar with central Floating Camera button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp)
                    .background(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 1. Blueprint Tab
                    NavItem(
                        icon = Icons.Default.Layers,
                        label = "Blueprint",
                        isSelected = activeTab == NavigationTab.BLUEPRINT,
                        onClick = { activeTab = NavigationTab.BLUEPRINT },
                        testTag = "tab_blueprint"
                    )

                    // 2. Storage / Materials Tab
                    NavItem(
                        icon = Icons.Default.Inventory2,
                        label = "Materials",
                        isSelected = activeTab == NavigationTab.MATERIALS,
                        onClick = { activeTab = NavigationTab.MATERIALS },
                        testTag = "tab_materials"
                    )

                    // Spacer for central camera button
                    Spacer(modifier = Modifier.width(48.dp))

                    // 3. CraftBot Chat Tab
                    NavItem(
                        icon = Icons.Default.Forum,
                        label = "CraftBot",
                        isSelected = activeTab == NavigationTab.CHAT,
                        onClick = { activeTab = NavigationTab.CHAT },
                        testTag = "tab_chat"
                    )

                    // 4. Saved Builds Tab
                    NavItem(
                        icon = Icons.Default.GridView,
                        label = "Builds",
                        isSelected = activeTab == NavigationTab.BUILDS,
                        onClick = { activeTab = NavigationTab.BUILDS },
                        testTag = "tab_builds"
                    )
                }

                // Central Floating Action Camera Button
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = (-20).dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = androidx.compose.foundation.BorderStroke(4.dp, MaterialTheme.colorScheme.background),
                        shadowElevation = 8.dp,
                        modifier = Modifier
                            .size(58.dp)
                            .clickable { activeTab = NavigationTab.SCAN }
                            .testTag("floating_camera_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoCamera,
                            contentDescription = "Scan Photo",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Crossfade(targetState = activeTab, label = "tab_crossfade") { tab ->
                when (tab) {
                    NavigationTab.BLUEPRINT -> {
                        val build = currentBuild
                        if (build != null) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                            ) {
                                LayerGridCanvas(
                                    build = build,
                                    activeLayerIndex = activeLayerIndex,
                                    placedBlockCoords = placedBlockCoords,
                                    onLayerSelected = { viewModel.setActiveLayerIndex(it) },
                                    onBlockToggled = { lIdx, r, c -> viewModel.toggleBlockPlaced(lIdx, r, c) }
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                // Quick switch to support guide
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { activeTab = NavigationTab.SUPPORT }
                                        .padding(vertical = 4.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Build,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = "Survival Mode Support Guidance",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "View scaffolding instructions, gravity block cautions & mob safety",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    NavigationTab.MATERIALS -> {
                        val build = currentBuild
                        if (build != null) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                            ) {
                                MaterialsListSection(
                                    build = build,
                                    gatheredMaterialIds = gatheredMaterialIds,
                                    onToggleMaterialGathered = { viewModel.toggleMaterialGathered(it) }
                                )
                            }
                        }
                    }

                    NavigationTab.SUPPORT -> {
                        val build = currentBuild
                        if (build != null) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                            ) {
                                SupportGuideSection(supportGuide = build.supportGuide)
                            }
                        }
                    }

                    NavigationTab.CHAT -> {
                        GeminiChatBotSection(
                            build = currentBuild,
                            messages = chatMessages,
                            isSending = isChatSending,
                            onSendMessage = { viewModel.sendChatMessage(it) }
                        )
                    }

                    NavigationTab.BUILDS -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                        ) {
                            SavedBuildsSection(
                                currentBuild = currentBuild,
                                savedBuilds = savedBuilds,
                                onSelectBuild = {
                                    viewModel.selectBuild(it)
                                    activeTab = NavigationTab.BLUEPRINT
                                },
                                onDeleteBuild = { viewModel.deleteSavedBuild(it) }
                            )
                        }
                    }

                    NavigationTab.SCAN -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                        ) {
                            PhotoScanSection(
                                selectedImageUri = selectedImageUri,
                                analysisState = analysisState,
                                onImageSelected = { viewModel.setSelectedImageUri(it) },
                                onAnalyzeRequested = { uri, notes ->
                                    viewModel.analyzeImage(uri, notes)
                                    activeTab = NavigationTab.BLUEPRINT
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NavItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .clickable { onClick() }
            .testTag(testTag)
            .padding(vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )
    }
}
