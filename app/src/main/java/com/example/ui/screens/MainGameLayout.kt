package com.example.ui.screens

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.with
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.viewmodel.GameViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun MainGameLayout(
    viewModel: GameViewModel
) {
    val stats by viewModel.playerStats.collectAsState()
    
    // Bottom navigation current tab state
    var currentTab by remember { mutableStateOf("island") } // "island", "industry", "pets", "shop", "operations"
    
    // Retro synthesizer tone generator
    val toneGenerator = remember {
        try {
            ToneGenerator(AudioManager.STREAM_MUSIC, 70)
        } catch (e: Exception) {
            null
        }
    }

    // Sound flow listener
    LaunchedEffect(stats.soundVolume) {
        viewModel.soundCue.collectLatest { cue ->
            if (stats.soundVolume <= 0f) return@collectLatest
            
            // Adjust volume dynamically or use standard tones
            try {
                when (cue) {
                    "click" -> toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 40)
                    "success" -> {
                        toneGenerator?.startTone(ToneGenerator.TONE_CDMA_PIP, 100)
                        launch {
                            kotlinx.coroutines.delay(100)
                            toneGenerator?.startTone(ToneGenerator.TONE_CDMA_PIP, 100)
                        }
                    }
                    "upgrade" -> {
                        toneGenerator?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 150)
                    }
                    "achievement" -> {
                        toneGenerator?.startTone(ToneGenerator.TONE_CDMA_CONFIRM, 250)
                    }
                    "prestige" -> {
                        toneGenerator?.startTone(ToneGenerator.TONE_CDMA_HIGH_L, 350)
                    }
                    "spin" -> {
                        repeat(5) { i ->
                            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 50)
                            kotlinx.coroutines.delay(100)
                        }
                    }
                }
            } catch (e: Exception) {
                // safeguard
            }
        }
    }

    // Dynamic background colors depending on user selection
    val backgroundBrush = when (stats.currentBgId) {
        "cyberpunk" -> Brush.verticalGradient(
            colors = listOf(
                Color(0xFF1A0B2E),
                Color(0xFF03010B)
            )
        )
        "deep_space" -> Brush.verticalGradient(
            colors = listOf(
                Color(0xFF0A111E),
                Color(0xFF010205)
            )
        )
        else -> Brush.verticalGradient( // "island" default warm sand (Natural Tones)
            colors = listOf(
                Color(0xFFFCF8F1),
                Color(0xFFF5EBE0)
            )
        )
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .testTag("main_bottom_nav"),
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                tonalElevation = 8.dp
            ) {
                val navItems = listOf(
                    NavigationTabItem("island", "Island", Icons.Default.Eco, "nav_tab_island"),
                    NavigationTabItem("industry", "Industry", Icons.Default.Factory, "nav_tab_industry"),
                    NavigationTabItem("pets", "Pets", Icons.Default.Pets, "nav_tab_pets"),
                    NavigationTabItem("shop", "Custom", Icons.Default.ShoppingBag, "nav_tab_shop"),
                    NavigationTabItem("operations", "Ops", Icons.Default.Menu, "nav_tab_ops")
                )

                navItems.forEach { item ->
                    val isSelected = currentTab == item.id
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { currentTab = item.id },
                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        label = { Text(text = item.label) },
                        modifier = Modifier.testTag(item.testTag)
                    )
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        // Render tab screens wrapped in animated fade transitions
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundBrush)
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = currentTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(150)) with fadeOut(animationSpec = tween(150))
                },
                label = "screen_navigation_content"
            ) { targetTab ->
                when (targetTab) {
                    "island" -> GamePlayScreen(viewModel = viewModel)
                    "industry" -> UpgradesScreen(viewModel = viewModel)
                    "pets" -> PetsScreen(viewModel = viewModel)
                    "shop" -> ShopScreen(viewModel = viewModel)
                    "operations" -> MoreMenuScreen(viewModel = viewModel)
                }
            }
        }
    }
}

data class NavigationTabItem(
    val id: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val testTag: String
)
