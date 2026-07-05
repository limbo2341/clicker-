package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.GameViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun MoreMenuScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    var expandedSection by remember { mutableStateOf<String?>("prestige") } // "prestige", "wheel", "billing", "stats", "settings"

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Island Operations",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        )
        Text(
            text = "Manage your prestige ascension, daily wheel spins, premium orders, stats, and configurations.",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("more_menu_list"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. PRESTIGE SYSTEM
            item {
                ExpandableSection(
                    title = "Prestige Ascension",
                    icon = Icons.Default.KeyboardDoubleArrowUp,
                    isExpanded = expandedSection == "prestige",
                    onToggle = { expandedSection = if (expandedSection == "prestige") null else "prestige" },
                    testTag = "prestige_header"
                ) {
                    PrestigeSubsection(viewModel = viewModel)
                }
            }

            // 1b. MILESTONES & QUESTS
            item {
                ExpandableSection(
                    title = "Milestones & Quests",
                    icon = Icons.Default.EmojiEvents,
                    isExpanded = expandedSection == "quests",
                    onToggle = { expandedSection = if (expandedSection == "quests") null else "quests" },
                    testTag = "quests_section_header"
                ) {
                    ActivitiesScreen(viewModel = viewModel)
                }
            }

            // 2. LUCKY WHEEL
            item {
                ExpandableSection(
                    title = "Lucky Wheel Spin",
                    icon = Icons.Default.Casino,
                    isExpanded = expandedSection == "wheel",
                    onToggle = { expandedSection = if (expandedSection == "wheel") null else "wheel" },
                    testTag = "wheel_header"
                ) {
                    LuckyWheelSubsection(viewModel = viewModel)
                }
            }

            // 3. STORE DONATIONS & PACKAGES
            item {
                ExpandableSection(
                    title = "Tropical Bank & Orders",
                    icon = Icons.Default.Storefront,
                    isExpanded = expandedSection == "billing",
                    onToggle = { expandedSection = if (expandedSection == "billing") null else "billing" },
                    testTag = "billing_header"
                ) {
                    DonationsSubsection(viewModel = viewModel)
                }
            }

            // 4. STATISTICS
            item {
                ExpandableSection(
                    title = "Empire Statistics",
                    icon = Icons.Default.BarChart,
                    isExpanded = expandedSection == "stats",
                    onToggle = { expandedSection = if (expandedSection == "stats") null else "stats" },
                    testTag = "stats_header"
                ) {
                    StatsSubsection(viewModel = viewModel)
                }
            }

            // 5. SETTINGS
            item {
                ExpandableSection(
                    title = "Island Configurations",
                    icon = Icons.Default.Settings,
                    isExpanded = expandedSection == "settings",
                    onToggle = { expandedSection = if (expandedSection == "settings") null else "settings" },
                    testTag = "settings_header"
                ) {
                    SettingsSubsection(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun ExpandableSection(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    testTag: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle() }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse" else "Expand",
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    content()
                }
            }
        }
    }
}

// --- SUBSECTIONS ---

@Composable
fun PrestigeSubsection(viewModel: GameViewModel) {
    val stats by viewModel.playerStats.collectAsState()
    val pointsToEarn by viewModel.prestigePointsToEarn.collectAsState()
    
    val canPrestige = pointsToEarn > 0

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Reset current run upgrades & coins to ascend as a divine master, earning Prestige Points. Each Prestige Point permanently increases both tap power and passive building income by +2%!",
            style = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        )
        
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            PrestigeStatBox(
                label = "Current Prestige",
                value = "${stats.prestigeCount} times"
            )
            PrestigeStatBox(
                label = "Prestige Points",
                value = "${stats.prestigePoints} pts"
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Ascending Now Awards:",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                )
                Text(
                    text = "+$pointsToEarn Prestige Points",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                )
                if (!canPrestige) {
                    Text(
                        text = "(Reach at least 1,000,000 coins to ascend)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color.Gray,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { viewModel.performPrestige() },
            enabled = canPrestige,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("prestige_ascend_btn"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Text(text = "ASCEND THE COCONUT EMPIRE", fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
fun PrestigeStatBox(label: String, value: String) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.width(130.dp)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    }
}

@Composable
fun LuckyWheelSubsection(viewModel: GameViewModel) {
    val stats by viewModel.playerStats.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    
    var spinning by remember { mutableStateOf(false) }
    var resultText by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Spin the sacred coconut wheel! Get a free daily spin or watch an ad to spin. Awards coins, massive diamond bags, or x5 modifiers!",
            style = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Simulated Wheel graphic
        Box(
            modifier = Modifier
                .size(140.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Casino,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(52.dp)
            )
            
            // Pointer indicator
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp, 20.dp)
                        .background(MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(4.dp))
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (spinning) {
            Text(
                text = "SPINNING THE COCONUT...",
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleMedium
            )
        } else {
            resultText?.let {
                Text(
                    text = "Landed on: $it!",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    coroutineScope.launch {
                        spinning = true
                        resultText = null
                        viewModel.spinLuckyWheel("FREE")
                        delay(3000)
                        spinning = false
                        resultText = "Lucky Coin Bonus / Diamonds"
                    }
                },
                enabled = !spinning,
                modifier = Modifier
                    .weight(1f)
                    .testTag("free_spin_btn"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(text = "FREE DAILY SPIN", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = {
                    coroutineScope.launch {
                        spinning = true
                        resultText = null
                        viewModel.simulateWatchAd("free_spin")
                        delay(3000)
                        spinning = false
                        resultText = "Ad Wheel Bonus Reward"
                    }
                },
                enabled = !spinning,
                modifier = Modifier
                    .weight(1f)
                    .testTag("ad_spin_btn"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "AD SPIN", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
fun DonationsSubsection(viewModel: GameViewModel) {
    val items = listOf(
        StorePackage("remove_ads", "No More Ads", "Permanently deletes all interstitials and banner ads.", "Remove Ads", Color(0xFFE040FB)),
        StorePackage("100_diamonds", "100 Diamonds Bag", "A standard canvas pouch packed with pristine gems.", "Buy $0.99", Color(0xFF00E5FF)),
        StorePackage("500_diamonds", "500 Diamonds Vault", "An industrial steel strongbox filled with blue diamond blocks.", "Buy $3.99", Color(0xFF00E5FF)),
        StorePackage("starter_pack", "VIP Starter Pack", "Instant +300 Diamonds, 10,000 Coins, and starter boosters.", "Buy $2.99", Color(0xFFFFD700)),
        StorePackage("ultimate_pack", "Ultimate Legend Pack", "+5,000 Diamonds, 1,000,000 Coins, +50 Premium Crystals.", "Buy $19.99", Color(0xFFFF4081))
    )

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Simulate official Google Play billing integrations. Order premium items to immediately unlock massive gems or speed modifiers.",
            style = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        items.forEach { pack ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .testTag("billing_pack_${pack.id}")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(pack.color.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (pack.id.contains("diamonds")) Icons.Default.Diamond else Icons.Default.CardMembership,
                            contentDescription = null,
                            tint = pack.color,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = pack.title,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        Text(
                            text = pack.desc,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        )
                    }

                    Button(
                        onClick = { viewModel.simulatePurchase(pack.id) },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier
                            .height(30.dp)
                            .testTag("purchase_btn_${pack.id}")
                    ) {
                        Text(text = pack.price, fontSize = 10.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

data class StorePackage(
    val id: String,
    val title: String,
    val desc: String,
    val price: String,
    val color: Color
)

@Composable
fun StatsSubsection(viewModel: GameViewModel) {
    val stats by viewModel.playerStats.collectAsState()
    val pets by viewModel.pets.collectAsState()
    val achievements by viewModel.achievements.collectAsState()

    val petsCollected = pets.count { it.isUnlocked }
    val achUnlocked = achievements.count { it.isUnlocked }

    val playTimeMinutes = stats.timePlayedSeconds / 60
    val playTimeRemainingSeconds = stats.timePlayedSeconds % 60
    val timeFormatted = "${playTimeMinutes}m ${playTimeRemainingSeconds}s"

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        StatRow(label = "Total Coconut Taps", value = stats.lifetimeTaps.toString())
        StatRow(label = "Lifetime Island Earnings", value = formatLargeNumber(stats.lifetimeCoins))
        StatRow(label = "Highest Tap Power Recorded", value = formatLargeNumber(viewModel.activeTapPower.collectAsState().value))
        StatRow(label = "Time Active in Paradise", value = timeFormatted)
        StatRow(label = "Prestige Ascension Level", value = "${stats.prestigeCount} times")
        StatRow(label = "Holographic Ads Watched", value = stats.adsWatched.toString())
        StatRow(label = "Premium Orders Completed", value = stats.purchasesMade.toString())
        StatRow(label = "Companion Pets Owned", value = "$petsCollected / ${pets.size}")
        StatRow(label = "Achievements Completed", value = "$achUnlocked / ${achievements.size}")
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        )
    }
}

@Composable
fun SettingsSubsection(viewModel: GameViewModel) {
    val stats by viewModel.playerStats.collectAsState()
    
    var soundVol by remember { mutableStateOf(stats.soundVolume) }
    var musicVol by remember { mutableStateOf(stats.musicVolume) }
    var vibrationEnabled by remember { mutableStateOf(stats.vibrationEnabled) }
    var darkMode by remember { mutableStateOf(stats.darkModeEnabled) }
    
    var showResetDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        // Sound Volume Slider
        Text(
            text = "Beep Sfx Volume: ${(soundVol * 100).toInt()}%",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
        )
        Slider(
            value = soundVol,
            onValueChange = {
                soundVol = it
                viewModel.saveSettings(vibrationEnabled, soundVol, musicVol, darkMode)
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Vibration Switch
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Haptic Click Vibration",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
            )
            Switch(
                checked = vibrationEnabled,
                onCheckedChange = {
                    vibrationEnabled = it
                    viewModel.saveSettings(vibrationEnabled, soundVol, musicVol, darkMode)
                },
                modifier = Modifier.testTag("vibration_switch")
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Ad watch double multiplier
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.simulateWatchAd("double_income") }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.OndemandVideo,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Watch Sponsored Video",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Instantly unlock x2 income booster for 3 full minutes!",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Reset progress
        Button(
            onClick = { showResetDialog = true },
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("settings_reset_btn"),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(text = "RESET ALL ISLAND PROGRESS", fontWeight = FontWeight.ExtraBold)
        }
        Spacer(modifier = Modifier.height(8.dp))

        if (showResetDialog) {
            AlertDialog(
                onDismissRequest = { showResetDialog = false },
                title = { Text(text = "Reset All Progress?") },
                text = { Text(text = "Warning! This will completely erase your coconut clicker profile, companion pets, and achievements. This action is absolutely permanent and cannot be undone.") },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.resetAllProgress()
                            showResetDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.testTag("confirm_reset_btn")
                    ) {
                        Text(text = "ERASE")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showResetDialog = false }) {
                        Text(text = "CANCEL")
                    }
                }
            )
        }
    }
}
