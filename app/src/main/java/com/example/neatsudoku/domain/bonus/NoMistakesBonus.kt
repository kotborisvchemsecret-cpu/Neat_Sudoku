package com.example.neatsudoku.domain.bonus

class NoMistakesBonus : IGameBonus {

    override val id = "no_mistakes"

    override fun calculate(context: BonusContext): BonusAward {
        return BonusAward(
            xp = if (context.mistakes == 0) 30 else 0,
            displayName = "No mistakes"
        )
    }
}