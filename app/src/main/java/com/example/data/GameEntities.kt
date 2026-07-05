package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_stats")
data class PlayerStats(
    @PrimaryKey val id: Int = 1,
    val coins: Double = 0.0,
    val diamonds: Long = 10,
    val goldenCoconuts: Long = 0,
    val platinumCoconuts: Long = 0,
    val premiumCrystals: Long = 0,
    val prestigePoints: Long = 0,
    val prestigeCount: Int = 0,
    val lifetimeTaps: Long = 0,
    val lifetimeCoins: Double = 0.0,
    val currentSkinId: String = "default",
    val currentBgId: String = "island",
    val currentThemeId: String = "default",
    val currentClickEffectId: String = "default",
    val currentMusicPackId: String = "default",
    val equippedPetId: String? = null,
    val lastDailyRewardClaimedDate: Long = 0,
    val dailyRewardStreak: Int = 0,
    val totalRewardClaims: Int = 0,
    val soundVolume: Float = 0.8f,
    val musicVolume: Float = 0.6f,
    val vibrationEnabled: Boolean = true,
    val darkModeEnabled: Boolean = true,
    val fpsOption: Int = 60,
    val timePlayedSeconds: Long = 0,
    val highestIncome: Double = 0.0,
    val adsWatched: Int = 0,
    val purchasesMade: Int = 0,
    val lastQuestGenerationDate: Long = 0,
    val eventCurrency: Long = 0,
    val currentEventId: String = "summer_festival"
)

@Entity(tableName = "upgrades")
data class UpgradeEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val level: Int = 0,
    val baseCost: Double,
    val costMultiplier: Double,
    val baseProduction: Double,
    val isAutoClicker: Boolean = true,
    val category: String = "building" // "finger" (tap upgrades) vs "building" (passive)
)

@Entity(tableName = "pets")
data class PetEntity(
    @PrimaryKey val id: String,
    val name: String,
    val rarity: String, // COMMON, RARE, EPIC, LEGENDARY, MYTHIC
    val level: Int = 1,
    val isUnlocked: Boolean = false,
    val bonusMultiplier: Float, // multiplier on tap or passive income
    val bonusType: String // "TAP" or "PASSIVE" or "DIAMOND"
)

@Entity(tableName = "quests")
data class QuestEntity(
    @PrimaryKey val id: String,
    val description: String,
    val targetValue: Long,
    val currentValue: Long = 0,
    val isCompleted: Boolean = false,
    val isClaimed: Boolean = false,
    val questType: String, // DAILY, WEEKLY, MONTHLY
    val rewardType: String, // COINS, DIAMONDS, CRYSTALS
    val rewardAmount: Double
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val targetValue: Long,
    val currentValue: Long = 0,
    val isUnlocked: Boolean = false,
    val rewardType: String, // DIAMONDS, COINS, CRYSTALS
    val rewardAmount: Double
)

@Entity(tableName = "shop_items")
data class ShopItemEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String, // SKIN, BG, EFFECT, MUSIC, THEME
    val cost: Double,
    val costType: String, // COINS, DIAMONDS, GOLDEN_COCONUTS, PLATINUM_COCONUTS, CRYSTALS
    val isUnlocked: Boolean = false,
    val description: String
)
