package com.example.neatsudoku.domain.bonus

import com.example.neatsudoku.domain.model.Difficulty

data class BonusContext(
    val difficulty: Difficulty,
    val baseXp: Int,
    val elapsedSeconds: Long,
    val mistakes: Int,
    val usedPencilNotes: Boolean,
    val isFirstWinToday: Boolean,
    val currentWinStreak: Int
)