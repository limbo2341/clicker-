package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.viewmodel.GameViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

// Visual particle data class
data class CoconutParticle(
    val id: Long,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val scale: Float,
    val color: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GamePlayScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val stats by viewModel.playerStats.collectAsState()
    val activeTapPower by viewModel.activeTapPower.collectAsState()
    val activeCps by viewModel.activeCps.collectAsState()
    val floatingTexts by viewModel.floatingTexts.collectAsState()
    val activeBoosters by viewModel.activeBoosters.collectAsState()
    
    val coroutineScope = rememberCoroutineScope()
    
    // Coconut elastic scale state
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "coconut_scale"
    )

    // Local click particle effects
    val particles = remember { mutableStateListOf<CoconutParticle>() }

    // Particle updater loop
    LaunchedEffect(Unit) {
        while (true) {
            delay(16) // ~60fps
            if (particles.isNotEmpty()) {
                val toRemove = mutableListOf<CoconutParticle>()
                for (i in particles.indices) {
                    val p = particles[i]
                    val nextY = p.y + p.vy
                    val nextX = p.x + p.vx
                    val nextVy = p.vy + 0.3f // gravity
                    val nextScale = p.scale - 0.02f
                    if (nextScale <= 0) {
                        toRemove.add(p)
                    } else {
                        particles[i] = p.copy(x = nextX, y = nextY, vy = nextVy, scale = nextScale)
                    }
                }
                particles.removeAll(toRemove)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // --- TOP STATS PANEL ---
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                ),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MonetizationOn,
                            contentDescription = "Coins",
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = formatLargeNumber(stats.coins),
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            ),
                            modifier = Modifier.testTag("coin_balance_text")
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.FlashOn,
                            contentDescription = "Passive Income",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "+${formatLargeNumber(activeCps)}/sec",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }

            // --- CURRENCY BAR ---
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                CurrencyIndicator(
                    icon = Icons.Default.Diamond,
                    count = stats.diamonds.toDouble(),
                    tint = Color(0xFF00E5FF)
                )
                CurrencyIndicator(
                    icon = Icons.Default.Eco,
                    count = stats.goldenCoconuts.toDouble(),
                    tint = Color(0xFFFFD700)
                )
                CurrencyIndicator(
                    icon = Icons.Default.Grade,
                    count = stats.platinumCoconuts.toDouble(),
                    tint = Color(0xFFE0E0E0)
                )
                CurrencyIndicator(
                    icon = Icons.Default.Favorite,
                    count = stats.premiumCrystals.toDouble(),
                    tint = Color(0xFFFF4081)
                )
            }

            // --- ACTIVE BOOSTERS PANEL ---
            if (activeBoosters.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    items(activeBoosters) { booster ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.padding(horizontal = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (booster.type.startsWith("x")) Icons.Default.Bolt else Icons.Default.TouchApp,
                                    contentDescription = "Booster Active",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${booster.type.uppercase()} (${booster.timeRemainingSeconds}s)",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // --- MAIN COCONUT BUTTON ---
            Spacer(modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .size(260.dp)
                    .scale(scale)
                    .clip(CircleShape)
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull()
                                if (change != null) {
                                    if (change.pressed && !isPressed) {
                                        isPressed = true
                                        val clickX = change.position.x - 130.dp.toPx()
                                        val clickY = change.position.y - 130.dp.toPx()
                                        
                                        coroutineScope.launch {
                                            viewModel.triggerTap(clickX, clickY)
                                        }

                                        repeat(10) {
                                            particles.add(
                                                CoconutParticle(
                                                    id = System.currentTimeMillis() + Random.nextLong(2000),
                                                    x = change.position.x,
                                                    y = change.position.y,
                                                    vx = Random.nextFloat() * 12f - 6f,
                                                    vy = Random.nextFloat() * -12f - 4f,
                                                    scale = Random.nextFloat() * 0.6f + 0.5f,
                                                    color = when (Random.nextInt(3)) {
                                                        0 -> Color(0xFFFFD700)
                                                        1 -> Color(0xFF00E676)
                                                        else -> Color.White
                                                    }
                                                )
                                            )
                                        }
                                    } else if (!change.pressed && isPressed) {
                                        isPressed = false
                                    }
                                }
                            }
                        }
                    }
                    .testTag("coconut_tap_button"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                Image(
                    painter = painterResource(id = R.drawable.img_coconut),
                    contentDescription = "Coconut to tap",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize(0.82f)
                        .clip(CircleShape)
                )
            }
            Spacer(modifier = Modifier.weight(1f))

            // --- BOTTOM INFO BAR ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.TouchApp,
                    contentDescription = "Tap Power Icon",
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Tap Power: +${formatLargeNumber(activeTapPower)}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        fontWeight = FontWeight.Medium
                    )
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        particles.forEach { p ->
            Box(
                modifier = Modifier
                    .offset(x = (p.x / 2.75f).dp, y = (p.y / 2.75f).dp)
                    .size((12 * p.scale).dp)
                    .background(p.color, shape = CircleShape)
            )
        }

        floatingTexts.forEach { ft ->
            val animatedY = remember { Animatable(ft.yOffset) }
            val animatedAlpha = remember { Animatable(1f) }
            
            LaunchedEffect(ft.id) {
                launch {
                    animatedY.animateTo(
                        targetValue = ft.yOffset - 150f,
                        animationSpec = tween(durationMillis = 800, easing = LinearOutSlowInEasing)
                    )
                }
                launch {
                    animatedAlpha.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(durationMillis = 800, easing = LinearOutSlowInEasing)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 130.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = ft.text,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 24.sp,
                        color = Color(ft.color).copy(alpha = animatedAlpha.value)
                    ),
                    modifier = Modifier
                        .offset(x = (ft.xOffset / 2.5f).dp, y = (animatedY.value / 2.5f).dp)
                )
            }
        }
    }
}

@Composable
fun CurrencyIndicator(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    count: Double,
    tint: Color
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = formatLargeNumber(count),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    }
}

fun formatLargeNumber(number: Double): String {
    return when {
        number >= 1.0e15 -> String.format("%.2f Quad", number / 1.0e15)
        number >= 1.0e12 -> String.format("%.2f Trill", number / 1.0e12)
        number >= 1.0e9 -> String.format("%.2f Bill", number / 1.0e9)
        number >= 1.0e6 -> String.format("%.2f Mill", number / 1.0e6)
        number >= 1_000.0 -> String.format("%.1fK", number / 1_000.0)
        else -> String.format("%.0f", number)
    }
}
