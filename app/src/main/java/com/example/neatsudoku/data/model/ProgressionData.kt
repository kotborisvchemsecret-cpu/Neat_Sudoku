package com.example.neatsudoku.data.model
import com.example.neatsudoku.domain.model.XpReward

data class ProgressionData(
    val totalXp: Int = 0,
    val unlockedAchievements: Set<String> = emptySet(),
    val lastWinDate: String? = null
)

data class GameReward(
    val gameId: String,
    val xp: Int,
    val achievementsUnlocked: Set<String>,
    val winDate: String
)

data class RewardResult(
    val awardedXp: Int,
    val totalXp: Int,
    val wasAlreadyProcessed: Boolean,
    val xpReward: XpReward? = null
)