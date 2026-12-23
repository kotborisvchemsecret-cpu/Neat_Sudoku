package com.example.neatsudoku.domain.model

data class LevelProgress(
    val level: Int,
    val xpIntoLevel: Int,
    val xpForNextLevel: Int
)

fun calculateLevelProgress(totalXp: Int): LevelProgress {
    var remainingXp = totalXp.coerceAtLeast(0)
    var level = 1

    while (true) {
        val requiredXp = (100 + (level - 1) * 50).coerceAtMost(500)

        if (remainingXp < requiredXp) {
            return LevelProgress(
                level = level,
                xpIntoLevel = remainingXp,
                xpForNextLevel = requiredXp
            )
        }

        remainingXp -= requiredXp
        level++
    }
}