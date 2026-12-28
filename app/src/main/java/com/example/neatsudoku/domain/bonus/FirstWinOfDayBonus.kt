package com.example.neatsudoku.domain.bonus

class FirstWinOfDayBonus : IGameBonus {

    override val id = "first_win_of_day"

    override fun calculate(context: BonusContext): BonusAward {
        return BonusAward(
            xp = if (context.isFirstWinToday) 50 else 0,
            displayName = "First win of the day"
        )
    }
}