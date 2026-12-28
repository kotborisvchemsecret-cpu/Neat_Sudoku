package com.example.neatsudoku.domain.bonus

import com.example.neatsudoku.domain.model.Difficulty

class TimeBonus : IGameBonus {

    override val id = "time_bonus"

    override fun calculate(context: BonusContext): BonusAward {
        val targetSeconds = when (context.difficulty) {
            Difficulty.EASY -> 4 * 60L
            Difficulty.MEDIUM -> 5 * 60L
            Difficulty.HARD -> 6 * 60L
            Difficulty.EXPERT -> 8 * 60L
        }

        val percentage = when {
            context.elapsedSeconds < targetSeconds -> 30
            context.elapsedSeconds < targetSeconds * 3 / 2 -> 15
            else -> 0
        }

        return BonusAward(
            xp = context.baseXp * percentage / 100,
            displayName = "Time bonus"
        )
    }
}