package com.example.neatsudoku.domain.bonus

class WinStreakMultiplier : XpMultiplier {

    override val id = "win_streak"

    override fun calculate(
        currentXp: Int,
        context: BonusContext
    ): BonusAward? {
        val streak = (context.currentWinStreak + 1).coerceAtMost(10)
        val percentage = streak * 5
        val bonusXp = currentXp * percentage / 100

        return if (bonusXp > 0) {
            BonusAward(
                xp = bonusXp,
                displayName = "Win streak ($streak)"
            )
        } else {
            null
        }
    }
}