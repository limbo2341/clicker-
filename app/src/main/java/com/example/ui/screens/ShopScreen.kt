package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import com.example.data.ShopItemEntity
import com.example.viewmodel.GameViewModel

@Composable
fun ShopScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val shopItems by viewModel.shopItems.collectAsState()
    val stats by viewModel.playerStats.collectAsState()
    
    var activeCategory by remember { mutableStateOf("SKIN") } // "SKIN", "BG", "THEME"

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Island Customization",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        )
        Text(
            text = "Express yourself with custom coconut skins, vibrant visual themes, and gorgeous background scenery.",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Category switches
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
                .padding(4.dp)
        ) {
            val categories = listOf("SKIN" to "Skins", "BG" to "Backgrounds", "THEME" to "Themes")
            categories.forEach { (cat, label) ->
                val isSelected = activeCategory == cat
                Button(
                    onClick = { activeCategory = cat },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("shop_tab_$cat")
                ) {
                    Text(text = label, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        val filteredItems = shopItems.filter { it.category == activeCategory }

        if (filteredItems.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("shop_grid"),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredItems, key = { it.id }) { item ->
                    val isEquipped = when (item.category) {
                        "SKIN" -> stats.currentSkinId == item.id.replace("skin_", "")
                        "BG" -> stats.currentBgId == item.id.replace("bg_", "")
                        "THEME" -> stats.currentThemeId == item.id.replace("theme_", "")
                        else -> false
                    }
                    ShopItemCard(
                        item = item,
                        isEquipped = isEquipped,
                        userCoins = stats.coins,
                        userDiamonds = stats.diamonds,
                        onBuy = { viewModel.buyShopItem(item) },
                        onEquip = { viewModel.selectShopItem(item) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopItemCard(
    item: ShopItemEntity,
    isEquipped: Boolean,
    userCoins: Double,
    userDiamonds: Long,
    onBuy: () -> Unit,
    onEquip: () -> Unit
) {
    val canAfford = if (item.costType == "COINS") userCoins >= item.cost else userDiamonds >= item.cost
    
    val cardBorderModifier = if (isEquipped) {
        Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(20.dp))
    } else {
        Modifier.border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
    }

    Card(
        onClick = { if (item.isUnlocked) onEquip() },
        modifier = Modifier
            .fillMaxWidth()
            .then(cardBorderModifier)
            .testTag("shop_item_${item.id}_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Visual Emblem representing category type
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = getShopItemIcon(item.id),
                    contentDescription = item.name,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = item.name,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = item.description,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                ),
                textAlign = TextAlign.Center,
                fontSize = 10.sp,
                maxLines = 2,
                modifier = Modifier.height(28.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (item.isUnlocked) {
                // Equip Status Indicator
                Button(
                    onClick = onEquip,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isEquipped) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = if (isEquipped) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .testTag("equip_btn_${item.id}")
                ) {
                    Text(
                        text = if (isEquipped) "EQUIPPED" else "EQUIP",
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp
                    )
                }
            } else {
                // Buy button with Price tag
                Button(
                    onClick = onBuy,
                    enabled = canAfford,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                    ),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .testTag("buy_item_btn_${item.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (item.costType == "COINS") Icons.Default.MonetizationOn else Icons.Default.Diamond,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        val costFormatted = if (item.costType == "COINS") {
                            formatLargeNumber(item.cost)
                        } else {
                            item.cost.toLong().toString()
                        }
                        Text(
                            text = costFormatted,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

fun getShopItemIcon(id: String): androidx.compose.ui.graphics.vector.ImageVector {
    return when {
        id.contains("skin_default") -> Icons.Default.Circle
        id.contains("skin_golden") -> Icons.Default.Stars
        id.contains("skin_galactic") -> Icons.Default.Cyclone
        id.contains("skin_spooky") -> Icons.Default.LocalActivity
        
        id.contains("bg_island") -> Icons.Default.BeachAccess
        id.contains("bg_cyberpunk") -> Icons.Default.GridGoldenratio
        id.contains("bg_space") -> Icons.Default.RocketLaunch
        
        id.contains("theme_default") -> Icons.Default.Palette
        id.contains("theme_emerald") -> Icons.Default.Eco
        id.contains("theme_neon") -> Icons.Default.FlashOn
        id.contains("theme_sunset") -> Icons.Default.WbSunny
        else -> Icons.Default.ShoppingBag
    }
}
