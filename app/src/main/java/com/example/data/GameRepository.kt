package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class GameRepository(private val gameDao: GameDao) {

    val playerStats: Flow<PlayerStats?> = gameDao.getPlayerStats()
    val upgrades: Flow<List<UpgradeEntity>> = gameDao.getUpgrades()
    val pets: Flow<List<PetEntity>> = gameDao.getPets()
    val quests: Flow<List<QuestEntity>> = gameDao.getQuests()
    val achievements: Flow<List<AchievementEntity>> = gameDao.getAchievements()
    val shopItems: Flow<List<ShopItemEntity>> = gameDao.getShopItems()

    suspend fun getPlayerStatsSync() = gameDao.getPlayerStatsSync()
    suspend fun savePlayerStats(stats: PlayerStats) = gameDao.insertPlayerStats(stats)

    suspend fun updateUpgrade(upgrade: UpgradeEntity) = gameDao.updateUpgrade(upgrade)
    suspend fun updatePet(pet: PetEntity) = gameDao.updatePet(pet)
    suspend fun updateQuest(quest: QuestEntity) = gameDao.updateQuest(quest)
    suspend fun updateAchievement(achievement: AchievementEntity) = gameDao.updateAchievement(achievement)
    suspend fun updateShopItem(item: ShopItemEntity) = gameDao.updateShopItem(item)

    suspend fun prestigeReset(keepPrestigePoints: Long, currentPrestigeCount: Int) {
        val currentStats = gameDao.getPlayerStatsSync() ?: PlayerStats()
        
        // 1. Reset Stats except prestige points, diamonds, etc.
        val newStats = currentStats.copy(
            coins = 0.0,
            prestigePoints = currentStats.prestigePoints + keepPrestigePoints,
            prestigeCount = currentStats.prestigeCount + 1,
            equippedPetId = currentStats.equippedPetId // keep pet
        )
        gameDao.insertPlayerStats(newStats)

        // 2. Reset Upgrade levels to 0
        val currentUpgrades = gameDao.getUpgradesSync()
        val resetUpgrades = currentUpgrades.map { it.copy(level = 0) }
        gameDao.insertUpgrades(resetUpgrades)
    }

    suspend fun fullReset() {
        gameDao.deletePlayerStats()
        gameDao.deleteUpgrades()
        gameDao.deletePets()
        gameDao.deleteQuests()
        gameDao.deleteAchievements()
        gameDao.deleteShopItems()
        seedDatabase(force = true)
    }

    suspend fun seedDatabase(force: Boolean = false) {
        val existingStats = gameDao.getPlayerStatsSync()
        if (existingStats != null && !force) {
            return // Database already seeded
        }

        // Initialize Player Stats
        val stats = PlayerStats()
        gameDao.insertPlayerStats(stats)

        // Seed Upgrades
        val defaultUpgrades = listOf(
            UpgradeEntity("better_finger", "Better Finger", "Increase tap power by +1", 0, 10.0, 1.15, 1.0, false, "finger"),
            UpgradeEntity("stronger_tap", "Stronger Tap", "Increase tap power by +5", 0, 100.0, 1.25, 5.0, false, "finger"),
            UpgradeEntity("double_click", "Double Click", "Increase tap power by +25", 0, 1000.0, 1.35, 25.0, false, "finger"),
            UpgradeEntity("triple_click", "Triple Click", "Increase tap power by +150", 0, 10000.0, 1.45, 150.0, false, "finger"),
            
            UpgradeEntity("auto_clicker", "Auto Clicker", "Automatically clicks every second (+0.5/s)", 0, 15.0, 1.15, 0.5, true, "building"),
            UpgradeEntity("coconut_farm", "Coconut Farm", "Grows coconuts passively (+4/s)", 0, 100.0, 1.15, 4.0, true, "building"),
            UpgradeEntity("plantation", "Plantation", "Expansive coconut grove (+32/s)", 0, 1100.0, 1.15, 32.0, true, "building"),
            UpgradeEntity("coconut_factory", "Coconut Factory", "Industrialized processing (+260/s)", 0, 12000.0, 1.15, 260.0, true, "building"),
            UpgradeEntity("shipping_company", "Shipping Company", "Export coconuts worldwide (+1,400/s)", 0, 130000.0, 1.15, 1400.0, true, "building"),
            UpgradeEntity("coconut_airlines", "Coconut Airlines", "Transport cargo via private fleet (+7,800/s)", 0, 1.4e6, 1.15, 7800.0, true, "building"),
            UpgradeEntity("laboratory", "Coconut Lab", "Synthesize genetically modified coconuts (+44,000/s)", 0, 2.0e7, 1.15, 44000.0, true, "building"),
            UpgradeEntity("space_station", "Space Station", "Orbiting coconut storage research facility (+260,000/s)", 0, 3.3e8, 1.15, 260000.0, true, "building"),
            UpgradeEntity("moon_base", "Moon Base", "Mine space coconuts on lunar soil (+1.6M/s)", 0, 5.1e9, 1.15, 1.6e6, true, "building"),
            UpgradeEntity("mars_colony", "Mars Colony", "Terraform the red planet for red coconuts (+10M/s)", 0, 7.5e10, 1.15, 1.0e7, true, "building"),
            UpgradeEntity("galaxy_generator", "Galaxy Generator", "Harness gravity of galactic spirals (+65M/s)", 0, 1.0e12, 1.15, 6.5e7, true, "building"),
            UpgradeEntity("universe_creator", "Universe Creator", "Spawn custom sub-realms full of coconuts (+430M/s)", 0, 1.5e13, 1.15, 4.3e8, true, "building")
        )
        gameDao.insertUpgrades(defaultUpgrades)

        // Seed Pets
        val defaultPets = listOf(
            PetEntity("monkey", "Chippy the Monkey", "COMMON", 1, false, 1.1f, "TAP"),
            PetEntity("parrot", "Polly the Parrot", "COMMON", 1, false, 1.1f, "PASSIVE"),
            PetEntity("crab", "Pinchy the Crab", "RARE", 1, false, 1.25f, "TAP"),
            PetEntity("turtle", "Shelly the Turtle", "RARE", 1, false, 1.25f, "PASSIVE"),
            PetEntity("dragon", "Drake the Dragon", "EPIC", 1, false, 1.5f, "TAP"),
            PetEntity("phoenix", "Blaze the Phoenix", "LEGENDARY", 1, false, 2.0f, "PASSIVE"),
            PetEntity("unicorn", "Celestia the Unicorn", "MYTHIC", 1, false, 3.0f, "TAP"),
            PetEntity("robot", "Byte the Robot", "MYTHIC", 1, false, 3.0f, "PASSIVE")
        )
        gameDao.insertPets(defaultPets)

        // Seed Shop Items
        val defaultShopItems = listOf(
            ShopItemEntity("skin_default", "Standard Coconut", "SKIN", 0.0, "COINS", true, "A healthy, hairy, whole brown coconut."),
            ShopItemEntity("skin_golden", "Golden Coconut", "SKIN", 250.0, "DIAMONDS", false, "A legendary glowing coconut forged in liquid gold."),
            ShopItemEntity("skin_galactic", "Galactic Sphere", "SKIN", 500.0, "DIAMONDS", false, "Harnesses the cosmic dust of ancient nebulas."),
            ShopItemEntity("skin_spooky", "Spooky Jack-O-Nut", "SKIN", 750.0, "DIAMONDS", false, "A scary pumpkin design with an eerie green light."),
            
            ShopItemEntity("bg_island", "Tropical Island", "BG", 0.0, "COINS", true, "Relax on the sandy beaches of the Coconut Paradise."),
            ShopItemEntity("bg_cyberpunk", "Cyber Neon City", "BG", 150.0, "DIAMONDS", false, "Futuristic grids and holographic projections."),
            ShopItemEntity("bg_space", "Outer Nebula", "BG", 300.0, "DIAMONDS", false, "Float amongst the stars in the distant galaxies."),
            
            ShopItemEntity("theme_default", "Natural Tones", "THEME", 0.0, "COINS", true, "A relaxing organic theme with warm sands and rich earthy tones."),
            ShopItemEntity("theme_emerald", "Emerald Isle", "THEME", 50.0, "DIAMONDS", false, "The classic, lush tropical green look."),
            ShopItemEntity("theme_neon", "Vaporwave", "THEME", 100.0, "DIAMONDS", false, "Vibrant cyan, magenta, and deep synthwave vibes."),
            ShopItemEntity("theme_sunset", "Sunset Pastel", "THEME", 100.0, "DIAMONDS", false, "Relaxing warm orange, peach, and soft violet tones.")
        )
        gameDao.insertShopItems(defaultShopItems)

        // Seed Quests
        val defaultQuests = listOf(
            QuestEntity("q_daily_taps", "Tap the Coconut 500 times today", 500, 0, false, false, "DAILY", "DIAMONDS", 15.0),
            QuestEntity("q_daily_upgrades", "Buy 5 upgrades", 5, 0, false, false, "DAILY", "COINS", 5000.0),
            QuestEntity("q_weekly_taps", "Tap 2,500 times this week", 2500, 0, false, false, "WEEKLY", "DIAMONDS", 100.0),
            QuestEntity("q_weekly_prestige", "Prestige once", 1, 0, false, false, "WEEKLY", "CRYSTALS", 5.0),
            QuestEntity("q_monthly_coins", "Collect 1 Billion coins total", 1000000000, 0, false, false, "MONTHLY", "DIAMONDS", 500.0)
        )
        gameDao.insertQuests(defaultQuests)

        // Seed Achievements (15 key achievements for full progression)
        val defaultAchievements = listOf(
            AchievementEntity("ach_taps_1", "Humble Tapper", "Tap the coconut 100 times", 100, 0, false, "DIAMONDS", 5.0),
            AchievementEntity("ach_taps_2", "Dedicated Clicker", "Tap the coconut 1,000 times", 1000, 0, false, "DIAMONDS", 15.0),
            AchievementEntity("ach_taps_3", "Symphony of Clicks", "Tap the coconut 10,000 times", 10000, 0, false, "DIAMONDS", 50.0),
            AchievementEntity("ach_taps_4", "Finger of Steel", "Tap the coconut 50,000 times", 50000, 0, false, "DIAMONDS", 150.0),
            
            AchievementEntity("ach_coins_1", "Coin Collector", "Earn 10,000 coins total", 10000, 0, false, "DIAMONDS", 10.0),
            AchievementEntity("ach_coins_2", "Millionaire", "Earn 1,000,000 coins total", 1000000, 0, false, "DIAMONDS", 25.0),
            AchievementEntity("ach_coins_3", "Billionaire Tycoon", "Earn 1,000,000,000 coins total", 1000000000, 0, false, "DIAMONDS", 100.0),
            AchievementEntity("ach_coins_4", "Galaxy Wealth", "Earn 1,000,000,000,000 coins total", 1000000000000, 0, false, "DIAMONDS", 500.0),
            
            AchievementEntity("ach_prestige_1", "New Beginnings", "Prestige 1 time", 1, 0, false, "CRYSTALS", 5.0),
            AchievementEntity("ach_prestige_2", "Master of Dimensions", "Prestige 5 times", 5, 0, false, "CRYSTALS", 25.0),
            
            AchievementEntity("ach_upgrades_1", "Gear Up", "Unlock any level 10 upgrade", 10, 0, false, "DIAMONDS", 15.0),
            AchievementEntity("ach_upgrades_2", "Industrial Giant", "Have 100 total passive buildings", 100, 0, false, "DIAMONDS", 50.0),
            
            AchievementEntity("ach_pets_1", "Zookeeper", "Unlock 2 pets", 2, 0, false, "DIAMONDS", 20.0),
            AchievementEntity("ach_pets_2", "Legendary Whisperer", "Hatch a Legendary or Mythic pet", 1, 0, false, "CRYSTALS", 10.0),
            
            AchievementEntity("ach_ads_1", "Ad Enthusiast", "Watch 5 reward videos", 5, 0, false, "DIAMONDS", 10.0)
        )
        gameDao.insertAchievements(defaultAchievements)
    }
}
