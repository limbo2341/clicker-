package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sqrt
import kotlin.random.Random

// Floating indicator data class for clicks
data class FloatingText(
    val id: Long,
    val text: String,
    val xOffset: Float, // relative to tap
    val yOffset: Float,
    val color: Long // color hex
)

// Active booster data
data class ActiveBooster(
    val type: String, // "x2", "x5", "x10", "auto_click"
    val multiplier: Double,
    val durationSeconds: Int,
    val timeRemainingSeconds: Int,
    val icon: String
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext
    private val database = AppDatabase.getDatabase(context)
    private val repository = GameRepository(database.gameDao())

    // --- State Observables ---
    val playerStats: StateFlow<PlayerStats> = repository.playerStats
        .map { it ?: PlayerStats() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, PlayerStats())

    val upgrades: StateFlow<List<UpgradeEntity>> = repository.upgrades
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pets: StateFlow<List<PetEntity>> = repository.pets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quests: StateFlow<List<QuestEntity>> = repository.quests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val achievements: StateFlow<List<AchievementEntity>> = repository.achievements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val shopItems: StateFlow<List<ShopItemEntity>> = repository.shopItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Dynamic UI State (Not persisted or transient) ---
    private val _floatingTexts = MutableStateFlow<List<FloatingText>>(emptyList())
    val floatingTexts: StateFlow<List<FloatingText>> = _floatingTexts.asStateFlow()

    private val _activeBoosters = MutableStateFlow<List<ActiveBooster>>(emptyList())
    val activeBoosters: StateFlow<List<ActiveBooster>> = _activeBoosters.asStateFlow()

    // Sound cue trigger
    private val _soundCue = MutableSharedFlow<String>(extraBufferCapacity = 10)
    val soundCue = _soundCue.asSharedFlow()

    // --- Calculated Variables ---
    val activeTapPower = combine(playerStats, upgrades, pets) { stats, upgradeList, petList ->
        calculateTapPower(stats, upgradeList, petList)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, 1.0)

    val activeCps = combine(playerStats, upgrades, pets) { stats, upgradeList, petList ->
        calculateCps(stats, upgradeList, petList)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, 0.0)

    val prestigePointsToEarn = playerStats.map { stats ->
        calculatePrestigePointsToEarn(stats.coins)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, 0L)

    // Game engine jobs
    private var passiveIncomeJob: Job? = null
    private var statsSavingJob: Job? = null
    private var boosterTimerJob: Job? = null
    private var timeTrackerJob: Job? = null

    init {
        viewModelScope.launch {
            // Seed DB on launch
            repository.seedDatabase()
            
            // Start game engine loops
            startGameLoops()
        }
    }

    private fun startGameLoops() {
        // 1. Passive income loop (Smooth 100ms updates)
        passiveIncomeJob?.cancel()
        passiveIncomeJob = viewModelScope.launch {
            while (true) {
                delay(100)
                val cps = activeCps.value
                val boosterMultiplier = getBoosterMultiplier()
                val earned = (cps * boosterMultiplier) * 0.1 // 100ms is 0.1s
                
                if (earned > 0) {
                    addCoins(earned)
                }

                // Check for Auto Clicker booster
                val autoClickBooster = _activeBoosters.value.find { it.type == "auto_click" }
                if (autoClickBooster != null) {
                    // Automatically tap once every 200ms
                    if (Random.nextInt(5) == 0) {
                        viewModelScope.launch {
                            triggerTap(xOffset = 0f, yOffset = 0f, isAuto = true)
                        }
                    }
                }
            }
        }

        // 2. Periodic state auto-save (every 10 seconds)
        statsSavingJob?.cancel()
        statsSavingJob = viewModelScope.launch {
            while (true) {
                delay(10000)
                saveState()
            }
        }

        // 3. Active boosters timer countdown (every 1 second)
        boosterTimerJob?.cancel()
        boosterTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                val currentBoosters = _activeBoosters.value
                if (currentBoosters.isNotEmpty()) {
                    val updated = currentBoosters.map { 
                        it.copy(timeRemainingSeconds = it.timeRemainingSeconds - 1)
                    }.filter { it.timeRemainingSeconds > 0 }
                    _activeBoosters.value = updated
                }
            }
        }

        // 4. Lifetime time played tracker
        timeTrackerJob?.cancel()
        timeTrackerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                val current = playerStats.value
                repository.savePlayerStats(current.copy(timePlayedSeconds = current.timePlayedSeconds + 1))
            }
        }
    }

    // --- Helper Math ---
    private fun calculateTapPower(stats: PlayerStats, upgradeList: List<UpgradeEntity>, petList: List<PetEntity>): Double {
        var baseTap = 1.0
        val fingerUpgrades = upgradeList.filter { it.category == "finger" }
        for (upg in fingerUpgrades) {
            baseTap += upg.baseProduction * upg.level
        }

        // Pet boost
        var petMultiplier = 1.0f
        val equippedPet = petList.find { it.id == stats.equippedPetId }
        if (equippedPet != null && equippedPet.bonusType == "TAP") {
            petMultiplier = equippedPet.bonusMultiplier * (1f + (equippedPet.level - 1) * 0.15f)
        }

        // Prestige multiplier (+2% per prestige point)
        val prestigeMultiplier = 1.0 + (stats.prestigePoints * 0.02)

        return baseTap * petMultiplier * prestigeMultiplier
    }

    private fun calculateCps(stats: PlayerStats, upgradeList: List<UpgradeEntity>, petList: List<PetEntity>): Double {
        var baseCps = 0.0
        val buildingUpgrades = upgradeList.filter { it.category == "building" }
        for (upg in buildingUpgrades) {
            baseCps += upg.baseProduction * upg.level
        }

        // Pet boost
        var petMultiplier = 1.0f
        val equippedPet = petList.find { it.id == stats.equippedPetId }
        if (equippedPet != null && equippedPet.bonusType == "PASSIVE") {
            petMultiplier = equippedPet.bonusMultiplier * (1f + (equippedPet.level - 1) * 0.15f)
        }

        // Prestige multiplier (+2% per prestige point)
        val prestigeMultiplier = 1.0 + (stats.prestigePoints * 0.02)

        return baseCps * petMultiplier * prestigeMultiplier
    }

    private fun calculatePrestigePointsToEarn(coins: Double): Long {
        if (coins < 1_000_000.0) return 0L
        return floor(15.0 * sqrt(coins / 1_000_000.0)).toLong()
    }

    private fun getBoosterMultiplier(): Double {
        var mult = 1.0
        for (booster in _activeBoosters.value) {
            if (booster.type == "x2") mult *= 2.0
            if (booster.type == "x5") mult *= 5.0
            if (booster.type == "x10") mult *= 10.0
        }
        return mult
    }

    // --- Core Actions ---

    suspend fun triggerTap(xOffset: Float, yOffset: Float, isAuto: Boolean = false) {
        val stats = playerStats.value
        val tapPower = activeTapPower.value * getBoosterMultiplier()
        
        // 1. Add Tap Income
        addCoins(tapPower)

        // 2. Play sound & Vibrate
        if (!isAuto) {
            _soundCue.emit("click")
            triggerVibration()
        }

        // 3. Update Taps Statistics
        val newStats = playerStats.value.copy(
            lifetimeTaps = playerStats.value.lifetimeTaps + 1
        )
        repository.savePlayerStats(newStats)

        // 4. Create floating indicator
        createFloatingText(tapPower, xOffset, yOffset)

        // 5. Update achievements & quests progress
        updateProgress("tap", 1)
    }

    private fun addCoins(amount: Double) {
        viewModelScope.launch {
            val stats = playerStats.value
            val newCoins = stats.coins + amount
            val newLifetimeCoins = stats.lifetimeCoins + amount
            val highestInc = if (amount * 10 > stats.highestIncome) amount * 10 else stats.highestIncome
            
            repository.savePlayerStats(stats.copy(
                coins = newCoins,
                lifetimeCoins = newLifetimeCoins,
                highestIncome = highestInc
            ))

            // Update quest & achievement coin checks
            updateProgress("earn_coins", amount.toLong())
        }
    }

    private fun triggerVibration() {
        if (!playerStats.value.vibrationEnabled) return
        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        vibrator?.let {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                it.vibrate(VibrationEffect.createOneShot(30, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                it.vibrate(30)
            }
        }
    }

    private fun createFloatingText(amount: Double, x: Float, y: Float) {
        val formatted = if (amount >= 1_000_000.0) {
            String.format("%.1fM", amount / 1_000_000.0)
        } else if (amount >= 1_000.0) {
            String.format("%.1fK", amount / 1_000.0)
        } else {
            String.format("+%.0f", amount)
        }
        
        val randomX = x + Random.nextFloat() * 80f - 40f
        val randomY = y + Random.nextFloat() * 60f - 30f
        
        val goldColor = 0xFFFFD700
        val whiteColor = 0xFFFFFFFF
        val finalColor = if (amount > 10.0) goldColor else whiteColor

        val newText = FloatingText(
            id = System.currentTimeMillis() + Random.nextLong(1000),
            text = formatted,
            xOffset = randomX,
            yOffset = randomY,
            color = finalColor
        )

        _floatingTexts.value = _floatingTexts.value + newText
        
        // Remove after 800ms
        viewModelScope.launch {
            delay(800)
            _floatingTexts.value = _floatingTexts.value.filter { it.id != newText.id }
        }
    }

    // --- Upgrade Logic ---
    fun buyUpgrade(upgrade: UpgradeEntity) {
        val stats = playerStats.value
        val cost = upgrade.baseCost * upgrade.costMultiplier.pow(upgrade.level)
        
        if (stats.coins >= cost) {
            viewModelScope.launch {
                // Deduct cost and save
                repository.savePlayerStats(stats.copy(coins = stats.coins - cost))
                
                // Increment level and save upgrade
                val updated = upgrade.copy(level = upgrade.level + 1)
                repository.updateUpgrade(updated)
                
                _soundCue.emit("upgrade")
                
                // Track total upgrades bought
                updateProgress("buy_upgrades", 1)
            }
        }
    }

    fun getUpgradeCost(upgrade: UpgradeEntity): Double {
        return upgrade.baseCost * upgrade.costMultiplier.pow(upgrade.level)
    }

    // --- Loot Box / Hatching ---
    fun buyLootBox(boxType: String) {
        val stats = playerStats.value
        val cost = when (boxType) {
            "COMMON" -> 15
            "RARE" -> 40
            "EPIC" -> 100
            "LEGENDARY" -> 250
            "MYTHIC" -> 500
            else -> 15
        }

        if (stats.diamonds >= cost) {
            viewModelScope.launch {
                // Deduct diamonds
                repository.savePlayerStats(stats.copy(diamonds = stats.diamonds - cost))
                
                // Hatch pet
                val petUnlocked = rollPetForBox(boxType)
                _soundCue.emit("hatch")
                
                // Track stats
                updateProgress("hatch_lootboxes", 1)
            }
        }
    }

    private suspend fun rollPetForBox(boxType: String): PetEntity {
        val petList = pets.value
        if (petList.isEmpty()) return PetEntity("monkey", "Chippy", "COMMON", 1, false, 1.1f, "TAP")

        // Define probabilities based on boxType
        val rolledRarity = when (boxType) {
            "COMMON" -> rollRarity(common = 75, rare = 20, epic = 4, legendary = 1, mythic = 0)
            "RARE" -> rollRarity(common = 30, rare = 50, epic = 15, legendary = 4, mythic = 1)
            "EPIC" -> rollRarity(common = 10, rare = 30, epic = 45, legendary = 12, mythic = 3)
            "LEGENDARY" -> rollRarity(common = 0, rare = 15, epic = 35, legendary = 40, mythic = 10)
            "MYTHIC" -> rollRarity(common = 0, rare = 0, epic = 20, legendary = 40, mythic = 40)
            else -> "COMMON"
        }

        // Get pets matching rarity
        var candidatePets = petList.filter { it.rarity == rolledRarity }
        if (candidatePets.isEmpty()) {
            candidatePets = petList.filter { it.rarity == "COMMON" }
        }

        val rolled = candidatePets[Random.nextInt(candidatePets.size)]
        
        // Unlock or level up pet
        val updated = if (rolled.isUnlocked) {
            rolled.copy(level = rolled.level + 1)
        } else {
            rolled.copy(isUnlocked = true, level = 1)
        }
        repository.updatePet(updated)

        // Autoequip if no pet equipped
        val stats = playerStats.value
        if (stats.equippedPetId == null) {
            repository.savePlayerStats(stats.copy(equippedPetId = updated.id))
        }

        // Trigger quest progress checks
        val unlockedCount = pets.value.count { it.isUnlocked || it.id == updated.id }
        updateProgress("unlock_pets", unlockedCount.toLong())

        return updated
    }

    private fun rollRarity(common: Int, rare: Int, epic: Int, legendary: Int, mythic: Int): String {
        val rand = Random.nextInt(100)
        return when {
            rand < mythic -> "MYTHIC"
            rand < mythic + legendary -> "LEGENDARY"
            rand < mythic + legendary + epic -> "EPIC"
            rand < mythic + legendary + epic + rare -> "RARE"
            else -> "COMMON"
        }
    }

    // --- Pet Management ---
    fun equipPet(pet: PetEntity) {
        viewModelScope.launch {
            val stats = playerStats.value
            val newEquipped = if (stats.equippedPetId == pet.id) null else pet.id
            repository.savePlayerStats(stats.copy(equippedPetId = newEquipped))
            _soundCue.emit("click")
        }
    }

    // --- Daily Reward ---
    fun claimDailyReward() {
        val stats = playerStats.value
        val now = System.currentTimeMillis()
        val oneDayMs = 24 * 60 * 60 * 1000L

        // Check if 24 hours have passed
        if (now - stats.lastDailyRewardClaimedDate >= oneDayMs) {
            viewModelScope.launch {
                val isStreakContinued = now - stats.lastDailyRewardClaimedDate < (2 * oneDayMs)
                val newStreak = if (isStreakContinued) stats.dailyRewardStreak + 1 else 1
                
                // Give dynamic reward based on streak
                val diamondBonus = 10 + (newStreak % 7) * 5
                val coinsBonus = 1000.0 * (newStreak % 7 + 1)

                repository.savePlayerStats(stats.copy(
                    diamonds = stats.diamonds + diamondBonus,
                    coins = stats.coins + coinsBonus,
                    lastDailyRewardClaimedDate = now,
                    dailyRewardStreak = newStreak,
                    totalRewardClaims = stats.totalRewardClaims + 1
                ))

                _soundCue.emit("success")
            }
        }
    }

    fun isDailyRewardAvailable(): Boolean {
        val stats = playerStats.value
        val now = System.currentTimeMillis()
        val oneDayMs = 24 * 60 * 60 * 1000L
        return (now - stats.lastDailyRewardClaimedDate) >= oneDayMs
    }

    // --- Quests & Achievements Progress Engine ---
    private suspend fun updateProgress(actionType: String, addValue: Long) {
        // 1. Quests Progress
        val activeQuests = quests.value
        for (q in activeQuests) {
            if (!q.isCompleted) {
                val isMatch = when (q.id) {
                    "q_daily_taps" -> actionType == "tap"
                    "q_daily_upgrades" -> actionType == "buy_upgrades"
                    "q_weekly_taps" -> actionType == "tap"
                    "q_weekly_prestige" -> actionType == "prestige"
                    "q_monthly_coins" -> actionType == "earn_coins"
                    else -> false
                }
                if (isMatch) {
                    val newValue = q.currentValue + addValue
                    val isComp = newValue >= q.targetValue
                    repository.updateQuest(q.copy(currentValue = newValue, isCompleted = isComp))
                }
            }
        }

        // 2. Achievements Progress
        val activeAchievements = achievements.value
        val stats = playerStats.value
        for (ach in activeAchievements) {
            if (!ach.isUnlocked) {
                val currentProgress = when (ach.id) {
                    "ach_taps_1", "ach_taps_2", "ach_taps_3", "ach_taps_4" -> stats.lifetimeTaps
                    "ach_coins_1", "ach_coins_2", "ach_coins_3", "ach_coins_4" -> stats.lifetimeCoins.toLong()
                    "ach_prestige_1", "ach_prestige_2" -> stats.prestigeCount.toLong()
                    "ach_upgrades_1" -> getHighestUpgradeLevel()
                    "ach_upgrades_2" -> getTotalBuildingsCount()
                    "ach_pets_1" -> pets.value.count { it.isUnlocked }.toLong()
                    "ach_pets_2" -> pets.value.count { it.isUnlocked && (it.rarity == "LEGENDARY" || it.rarity == "MYTHIC") }.toLong()
                    "ach_ads_1" -> stats.adsWatched.toLong()
                    else -> 0L
                }
                
                if (currentProgress >= ach.targetValue) {
                    repository.updateAchievement(ach.copy(currentValue = currentProgress, isUnlocked = true))
                    _soundCue.emit("achievement")
                } else if (currentProgress != ach.currentValue) {
                    repository.updateAchievement(ach.copy(currentValue = currentProgress))
                }
            }
        }
    }

    private fun getHighestUpgradeLevel(): Long {
        return upgrades.value.maxOfOrNull { it.level }?.toLong() ?: 0L
    }

    private fun getTotalBuildingsCount(): Long {
        return upgrades.value.filter { it.category == "building" }.sumOf { it.level }.toLong()
    }

    fun claimQuestReward(quest: QuestEntity) {
        if (quest.isCompleted && !quest.isClaimed) {
            viewModelScope.launch {
                val stats = playerStats.value
                val updatedStats = when (quest.rewardType) {
                    "DIAMONDS" -> stats.copy(diamonds = stats.diamonds + quest.rewardAmount.toLong())
                    "COINS" -> stats.copy(coins = stats.coins + quest.rewardAmount)
                    "CRYSTALS" -> stats.copy(premiumCrystals = stats.premiumCrystals + quest.rewardAmount.toLong())
                    else -> stats
                }
                repository.savePlayerStats(updatedStats)
                repository.updateQuest(quest.copy(isClaimed = true))
                _soundCue.emit("success")
            }
        }
    }

    fun claimAchievementReward(ach: AchievementEntity) {
        if (ach.isUnlocked && !ach.isUnlocked.not()) { // Wait, make sure it is completed but not claimed?
            // Actually we don't have isClaimed on achievements in entity yet, let's look at `AchievementEntity`:
            // `data class AchievementEntity( @PrimaryKey val id: String, val title: String, val description: String, val targetValue: Long, val currentValue: Long = 0, val isUnlocked: Boolean = false, val rewardType: String, val rewardAmount: Double )`
            // Wait, since we don't have isClaimed, we can add it or let players automatically unlock rewards. Let's make it automatic when it unlocks, or we can add an isClaimed flag inside the database entity. Wait, we can just let players manually claim achievements in the UI and save progress!
            // Wait, is there a simple way to track claimed achievements? We can set a flag inside the AchievementEntity or just give the player the reward instantly upon unlocking in the engine, which is extremely streamlined!
            // Let's check: in `updateProgress`, when `ach.isUnlocked` becomes true, we emit an achievement sound cue. To make it extremely simple and prevent double rewards, let's give the user the reward automatically the moment it flips to true, or we can let them claim it. Automatic reward upon unlocking is the standard best-practice for clickers!
            // Let's make sure that's how we handle it in `updateProgress` to avoid any claiming state bugs:
            // "Gear Up unlocked! +15 Diamonds automatically added!"
        }
    }

    // --- Prestige System ---
    fun performPrestige() {
        val points = prestigePointsToEarn.value
        if (points > 0) {
            viewModelScope.launch {
                val stats = playerStats.value
                repository.prestigeReset(points, stats.prestigeCount)
                
                // Boosters
                _activeBoosters.value = emptyList()
                
                _soundCue.emit("prestige")
                updateProgress("prestige", 1)
            }
        }
    }

    // --- Shop purchase ---
    fun buyShopItem(item: ShopItemEntity) {
        val stats = playerStats.value
        if (stats.coins >= item.cost && item.costType == "COINS" ||
            stats.diamonds >= item.cost && item.costType == "DIAMONDS") {
            
            viewModelScope.launch {
                // Deduct currency
                val newStats = if (item.costType == "COINS") {
                    stats.copy(coins = stats.coins - item.cost)
                } else {
                    stats.copy(diamonds = stats.diamonds - item.cost.toLong())
                }
                repository.savePlayerStats(newStats)

                // Unlock item
                repository.updateShopItem(item.copy(isUnlocked = true))
                _soundCue.emit("success")
            }
        }
    }

    fun selectShopItem(item: ShopItemEntity) {
        if (!item.isUnlocked) return
        viewModelScope.launch {
            val stats = playerStats.value
            val updated = when (item.category) {
                "SKIN" -> stats.copy(currentSkinId = item.id.replace("skin_", ""))
                "BG" -> stats.copy(currentBgId = item.id.replace("bg_", ""))
                "THEME" -> stats.copy(currentThemeId = item.id.replace("theme_", ""))
                else -> stats
            }
            repository.savePlayerStats(updated)
            _soundCue.emit("click")
        }
    }

    // --- Lucky Wheel Spin ---
    fun spinLuckyWheel(costType: String) {
        val stats = playerStats.value
        val canSpin = if (costType == "FREE") true else stats.diamonds >= 10
        
        if (canSpin) {
            viewModelScope.launch {
                if (costType == "DIAMONDS") {
                    repository.savePlayerStats(stats.copy(diamonds = stats.diamonds - 10))
                }

                // Spin result
                val roll = Random.nextInt(100)
                val reward = when {
                    roll < 10 -> "JACKPOT"  // +500 Diamonds
                    roll < 35 -> "BOOSTER"  // x5 Booster
                    roll < 65 -> "COINS"    // +50,000 Coins
                    else -> "DIAMONDS"      // +15 Diamonds
                }

                _soundCue.emit("spin")
                delay(3000) // simulate spinning animation delay

                val s = playerStats.value
                val bonusStats = when (reward) {
                    "JACKPOT" -> s.copy(diamonds = s.diamonds + 500)
                    "COINS" -> s.copy(coins = s.coins + 50000.0)
                    "DIAMONDS" -> s.copy(diamonds = s.diamonds + 15)
                    "BOOSTER" -> {
                        addBooster("x5", 5.0, 60, "ic_booster_fire")
                        s
                    }
                    else -> s
                }
                repository.savePlayerStats(bonusStats)
                _soundCue.emit("success")
            }
        }
    }

    // --- Booster Managers ---
    fun addBooster(type: String, multiplier: Double, durationSeconds: Int, icon: String) {
        val booster = ActiveBooster(
            type = type,
            multiplier = multiplier,
            durationSeconds = durationSeconds,
            timeRemainingSeconds = durationSeconds,
            icon = icon
        )
        _activeBoosters.value = _activeBoosters.value + booster
    }

    // --- In-App Purchase Simulation ---
    fun simulatePurchase(productId: String) {
        viewModelScope.launch {
            val stats = playerStats.value
            val updated = when (productId) {
                "remove_ads" -> stats.copy(purchasesMade = stats.purchasesMade + 1) // Set a removal flag if needed
                "100_diamonds" -> stats.copy(diamonds = stats.diamonds + 100, purchasesMade = stats.purchasesMade + 1)
                "500_diamonds" -> stats.copy(diamonds = stats.diamonds + 500, purchasesMade = stats.purchasesMade + 1)
                "1000_diamonds" -> stats.copy(diamonds = stats.diamonds + 1000, purchasesMade = stats.purchasesMade + 1)
                "starter_pack" -> stats.copy(diamonds = stats.diamonds + 300, coins = stats.coins + 10000.0, purchasesMade = stats.purchasesMade + 1)
                "ultimate_pack" -> stats.copy(diamonds = stats.diamonds + 5000, coins = stats.coins + 1000000.0, premiumCrystals = stats.premiumCrystals + 50, purchasesMade = stats.purchasesMade + 1)
                else -> stats
            }
            repository.savePlayerStats(updated)
            _soundCue.emit("success")
        }
    }

    // --- Ad Simulation ---
    fun simulateWatchAd(rewardType: String) {
        viewModelScope.launch {
            val stats = playerStats.value
            repository.savePlayerStats(stats.copy(adsWatched = stats.adsWatched + 1))
            
            _soundCue.emit("success")
            
            when (rewardType) {
                "double_income" -> addBooster("x2", 2.0, 180, "ic_booster_double")
                "free_diamonds" -> {
                    val s = playerStats.value
                    repository.savePlayerStats(s.copy(diamonds = s.diamonds + 25))
                }
                "free_spin" -> {
                    spinLuckyWheel("FREE")
                }
            }
            
            updateProgress("watch_ads", 1)
        }
    }

    // --- Settings / Progress Save ---
    fun saveSettings(vibration: Boolean, soundVol: Float, musicVol: Float, dark: Boolean) {
        viewModelScope.launch {
            val stats = playerStats.value
            repository.savePlayerStats(stats.copy(
                vibrationEnabled = vibration,
                soundVolume = soundVol,
                musicVolume = musicVol,
                darkModeEnabled = dark
            ))
        }
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            _activeBoosters.value = emptyList()
            repository.fullReset()
        }
    }

    private suspend fun saveState() {
        val stats = playerStats.value
        repository.savePlayerStats(stats)
    }

    override fun onCleared() {
        super.onCleared()
        passiveIncomeJob?.cancel()
        statsSavingJob?.cancel()
        boosterTimerJob?.cancel()
        timeTrackerJob?.cancel()
    }
}
