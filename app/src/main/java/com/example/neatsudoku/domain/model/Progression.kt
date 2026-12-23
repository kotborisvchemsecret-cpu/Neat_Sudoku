package com.example.neatsudoku.domain.model

data class XpReward(
    val baseXp: Int,
    val timeBonusXp: Int,
    val noNotesBonusXp: Int,
    val noMistakesBonusXp: Int,
    val firstWinBonusXp: Int,
    val elapsedSeconds: Long,
    val newAchievements: Set<String> = emptySet()
) {
    val totalXp: Int
        get() = baseXp + timeBonusXp + noNotesBonusXp +
                noMistakesBonusXp + firstWinBonusXp
}