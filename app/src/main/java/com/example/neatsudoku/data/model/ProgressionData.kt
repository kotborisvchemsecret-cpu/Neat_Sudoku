package com.example.neatsudoku.data.model
import com.example.neatsudoku.domain.model.XpReward

data class ProgressionData(
    val totalXp: Int = 0,
    val unlockedAchievements: Set<String> = emptySet(),
    val lastWinDate: String? = null,
    val currentWinStreak: Int = 0
)

data class GameReward(
    val gameId: String,
    val xp: Int
)

data class RewardResult(
    val awardedXp: Int,
    val totalXp: Int,
    val wasAlreadyProcessed: Boolean,
    val xpReward: XpReward? = null
)