package com.example.neatsudoku.domain.model

import com.example.neatsudoku.domain.bonus.BonusAward

data class XpReward(
    val baseXp: Int,
    val bonuses: List<BonusAward>,
    val elapsedSeconds: Long,
    val newAchievements: Set<String> = emptySet()
) {
    val totalXp: Int
        get() = baseXp + bonuses.sumOf { it.xp }
}