package com.example.neatsudoku.domain.bonus

class DailyWinMultiplier : XpMultiplier {

    override val id = "daily_multiplier"

    override fun calculate(
        currentXp: Int,
        context: BonusContext
    ): BonusAward? {
        if (!context.isFirstWinToday) return null

        return if (currentXp > 0) {
            BonusAward(
                xp = currentXp,
                displayName = "First win today (2x)"
            )
        } else {
            null
        }
    }
}