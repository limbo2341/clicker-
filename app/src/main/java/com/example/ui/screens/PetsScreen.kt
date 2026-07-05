package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PetEntity
import com.example.viewmodel.GameViewModel

@Composable
fun PetsScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val pets by viewModel.pets.collectAsState()
    val stats by viewModel.playerStats.collectAsState()
    
    var activeTab by remember { mutableStateOf("collection") } // "collection" or "hatch"

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Island Pets & Companions",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        )
        Text(
            text = "Collect pets from secret coconut islands and gain massive bonuses.",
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
            val tabs = listOf("collection" to "Collection", "hatch" to "Hatch Eggs")
            tabs.forEach { (tab, title) ->
                val isSelected = activeTab == tab
                Button(
                    onClick = { activeTab = tab },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pet_tab_$tab")
                ) {
                    Text(text = title, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (activeTab == "collection") {
            // Collection Tab
            if (pets.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("pets_grid"),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(pets, key = { it.id }) { pet ->
                        val isEquipped = stats.equippedPetId == pet.id
                        PetCard(
                            pet = pet,
                            isEquipped = isEquipped,
                            onEquip = { viewModel.equipPet(pet) }
                        )
                    }
                }
            }
        } else {
            // Hatch Tab (Loot Boxes)
            val boxTypes = listOf(
                LootBoxInfo("COMMON", "Island Cocoon", 15, Color(0xFF81C784), "Chippy and Polly"),
                LootBoxInfo("RARE", "Emerald Cocoon", 40, Color(0xFF4FC3F7), "Shelly and Pinchy"),
                LootBoxInfo("EPIC", "Sapphire Nest", 100, Color(0xFFBA68C8), "Drake the Dragon"),
                LootBoxInfo("LEGENDARY", "Molten Nest", 250, Color(0xFFFFB74D), "Blaze the Phoenix"),
                LootBoxInfo("MYTHIC", "Cosmic Core", 500, Color(0xFFFF8A80), "Celestia & Byte")
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("loot_box_list"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(boxTypes) { box ->
                    LootBoxRow(
                        box = box,
                        userDiamonds = stats.diamonds,
                        onHatch = { viewModel.buyLootBox(box.type) }
                    )
                }
            }
        }
    }
}

data class LootBoxInfo(
    val type: String,
    val name: String,
    val cost: Int,
    val color: Color,
    val description: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetCard(
    pet: PetEntity,
    isEquipped: Boolean,
    onEquip: () -> Unit
) {
    val rarityColor = getRarityColor(pet.rarity)
    
    val cardBorderModifier = if (isEquipped) {
        Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(20.dp))
    } else if (pet.isUnlocked) {
        Modifier.border(1.dp, rarityColor.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
    } else {
        Modifier
    }

    Card(
        onClick = { if (pet.isUnlocked) onEquip() },
        modifier = Modifier
            .fillMaxWidth()
            .then(cardBorderModifier)
            .testTag("pet_${pet.id}_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (pet.isUnlocked) {
                MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
            } else {
                MaterialTheme.colorScheme.surface.copy(alpha = 0.35f)
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Pet Emblem / Icon
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                rarityColor.copy(alpha = 0.3f),
                                Color.Transparent
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = getPetIcon(pet.id),
                    contentDescription = pet.name,
                    tint = if (pet.isUnlocked) rarityColor else Color.Gray,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Pet Name
            Text(
                text = if (pet.isUnlocked) pet.name else "???",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = if (pet.isUnlocked) MaterialTheme.colorScheme.onSurface else Color.Gray
                ),
                textAlign = TextAlign.Center,
                maxLines = 1
            )

            // Rarity Tag
            Text(
                text = pet.rarity,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Black,
                    color = rarityColor
                ),
                fontSize = 10.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Level / Bonus
            if (pet.isUnlocked) {
                Text(
                    text = "Lv. ${pet.level}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                )
                
                val bonusAmt = (pet.bonusMultiplier * (1f + (pet.level - 1) * 0.15f) - 1.0f) * 100
                val desc = if (pet.bonusType == "TAP") "Tap Power" else "Passive CPS"
                Text(
                    text = String.format("+%.0f%% %s", bonusAmt, desc),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    ),
                    fontSize = 10.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Equip Status Indicator
                Badge(
                    containerColor = if (isEquipped) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = if (isEquipped) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer
                ) {
                    Text(
                        text = if (isEquipped) "EQUIPPED" else "TAP TO EQUIP",
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp
                    )
                }
            } else {
                Text(
                    text = "LOCKED",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color.Gray,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = "Hatch from egg",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color.Gray.copy(alpha = 0.7f)
                    ),
                    fontSize = 9.sp
                )
            }
        }
    }
}

@Composable
fun LootBoxRow(
    box: LootBoxInfo,
    userDiamonds: Long,
    onHatch: () -> Unit
) {
    val canAfford = userDiamonds >= box.cost

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("box_${box.type}_row"),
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
            // Animated Egg Logo
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(box.color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Egg,
                    contentDescription = box.name,
                    tint = box.color,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Box Info
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = box.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
                Text(
                    text = "Notable: ${box.description}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Hatch Button
            Button(
                onClick = onHatch,
                enabled = canAfford,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier.testTag("hatch_btn_${box.type}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Diamond,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${box.cost}",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

fun getRarityColor(rarity: String): Color {
    return when (rarity) {
        "COMMON" -> Color(0xFF81C784)
        "RARE" -> Color(0xFF29B6F6)
        "EPIC" -> Color(0xFFAB47BC)
        "LEGENDARY" -> Color(0xFFFF9800)
        "MYTHIC" -> Color(0xFFEF5350)
        else -> Color.White
    }
}

fun getPetIcon(id: String): androidx.compose.ui.graphics.vector.ImageVector {
    return when (id) {
        "monkey" -> Icons.Default.Pets
        "parrot" -> Icons.Default.FlutterDash
        "crab" -> Icons.Default.Animation
        "turtle" -> Icons.Default.Shield
        "dragon" -> Icons.Default.LocalFireDepartment
        "phoenix" -> Icons.Default.Cyclone
        "unicorn" -> Icons.Default.AutoAwesome
        "robot" -> Icons.Default.SmartToy
        else -> Icons.Default.Pets
    }
}
