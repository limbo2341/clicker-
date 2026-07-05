package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UpgradeEntity
import com.example.viewmodel.GameViewModel

@Composable
fun UpgradesScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val upgrades by viewModel.upgrades.collectAsState()
    val stats by viewModel.playerStats.collectAsState()
    
    var selectedCategory by remember { mutableStateOf("building") } // "finger" or "building"

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Upgrades & Industry",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        )
        Text(
            text = "Invest your coins to scale up production and reach clicker godhood.",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
            )
        )
        
        Spacer(modifier = Modifier.height(16.dp))

        // Tab Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
                .padding(4.dp)
        ) {
            val tabs = listOf("building" to "Buildings", "finger" to "Fingers")
            tabs.forEach { (category, title) ->
                val isSelected = selectedCategory == category
                Button(
                    onClick = { selectedCategory = category },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_$category")
                ) {
                    Text(text = title, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Upgrades List
        val filteredUpgrades = upgrades.filter { it.category == selectedCategory }
        
        if (filteredUpgrades.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("upgrades_list"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredUpgrades, key = { it.id }) { upgrade ->
                    val cost = viewModel.getUpgradeCost(upgrade)
                    val canAfford = stats.coins >= cost
                    
                    UpgradeItemCard(
                        upgrade = upgrade,
                        cost = cost,
                        canAfford = canAfford,
                        onBuy = { viewModel.buyUpgrade(upgrade) }
                    )
                }
            }
        }
    }
}

@Composable
fun UpgradeItemCard(
    upgrade: UpgradeEntity,
    cost: Double,
    canAfford: Boolean,
    onBuy: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("upgrade_${upgrade.id}_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Upgrade Icon Placeholder
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = getUpgradeIcon(upgrade.id),
                    contentDescription = upgrade.name,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Text Info
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = upgrade.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
                Text(
                    text = upgrade.description,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    ),
                    maxLines = 2
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Badge(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ) {
                        Text(
                            text = "Lv. ${upgrade.level}",
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    val productionText = if (upgrade.category == "finger") {
                        "+${formatLargeNumber(upgrade.baseProduction)}/tap"
                    } else {
                        "+${formatLargeNumber(upgrade.baseProduction)}/s"
                    }
                    Text(
                        text = productionText,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Buy Button
            Button(
                onClick = onBuy,
                enabled = canAfford,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .widthIn(min = 90.dp)
                    .testTag("buy_btn_${upgrade.id}")
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "BUY",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp
                    )
                    Text(
                        text = formatLargeNumber(cost),
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

// Map upgrade string ids to Material Icons nicely
fun getUpgradeIcon(id: String): androidx.compose.ui.graphics.vector.ImageVector {
    return when (id) {
        "better_finger" -> Icons.Default.TouchApp
        "stronger_tap" -> Icons.Default.PanTool
        "double_click" -> Icons.Default.Mouse
        "triple_click" -> Icons.Default.KeyboardDoubleArrowUp
        "auto_clicker" -> Icons.Default.Bolt
        "coconut_farm" -> Icons.Default.LocalFlorist
        "plantation" -> Icons.Default.Forest
        "coconut_factory" -> Icons.Default.Factory
        "shipping_company" -> Icons.Default.LocalShipping
        "coconut_airlines" -> Icons.Default.Flight
        "laboratory" -> Icons.Default.Science
        "space_station" -> Icons.Default.RocketLaunch
        "moon_base" -> Icons.Default.NightsStay
        "mars_colony" -> Icons.Default.Public
        "galaxy_generator" -> Icons.Default.Cyclone
        "universe_creator" -> Icons.Default.AllInclusive
        else -> Icons.Default.Upgrade
    }
}
