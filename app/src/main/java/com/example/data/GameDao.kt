package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {

    // --- Player Stats ---
    @Query("SELECT * FROM player_stats WHERE id = 1 LIMIT 1")
    fun getPlayerStats(): Flow<PlayerStats?>

    @Query("SELECT * FROM player_stats WHERE id = 1 LIMIT 1")
    suspend fun getPlayerStatsSync(): PlayerStats?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlayerStats(stats: PlayerStats)

    // --- Upgrades ---
    @Query("SELECT * FROM upgrades")
    fun getUpgrades(): Flow<List<UpgradeEntity>>

    @Query("SELECT * FROM upgrades")
    suspend fun getUpgradesSync(): List<UpgradeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUpgrades(upgrades: List<UpgradeEntity>)

    @Update
    suspend fun updateUpgrade(upgrade: UpgradeEntity)

    // --- Pets ---
    @Query("SELECT * FROM pets")
    fun getPets(): Flow<List<PetEntity>>

    @Query("SELECT * FROM pets")
    suspend fun getPetsSync(): List<PetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPets(pets: List<PetEntity>)

    @Update
    suspend fun updatePet(pet: PetEntity)

    // --- Quests ---
    @Query("SELECT * FROM quests")
    fun getQuests(): Flow<List<QuestEntity>>

    @Query("SELECT * FROM quests")
    suspend fun getQuestsSync(): List<QuestEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuests(quests: List<QuestEntity>)

    @Update
    suspend fun updateQuest(quest: QuestEntity)

    // --- Achievements ---
    @Query("SELECT * FROM achievements")
    fun getAchievements(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements")
    suspend fun getAchievementsSync(): List<AchievementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievements(achievements: List<AchievementEntity>)

    @Update
    suspend fun updateAchievement(achievement: AchievementEntity)

    // --- Shop Items ---
    @Query("SELECT * FROM shop_items")
    fun getShopItems(): Flow<List<ShopItemEntity>>

    @Query("SELECT * FROM shop_items")
    suspend fun getShopItemsSync(): List<ShopItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShopItems(items: List<ShopItemEntity>)

    @Update
    suspend fun updateShopItem(item: ShopItemEntity)

    // --- Mass Reset (Prestige / Reset Progress) ---
    @Query("DELETE FROM player_stats")
    suspend fun deletePlayerStats()

    @Query("DELETE FROM upgrades")
    suspend fun deleteUpgrades()

    @Query("DELETE FROM pets")
    suspend fun deletePets()

    @Query("DELETE FROM quests")
    suspend fun deleteQuests()

    @Query("DELETE FROM achievements")
    suspend fun deleteAchievements()

    @Query("DELETE FROM shop_items")
    suspend fun deleteShopItems()
}
