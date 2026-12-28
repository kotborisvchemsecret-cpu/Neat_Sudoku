package com.example.neatsudoku.domain.bonus

class BonusCalculator(
    private val bonuses: List<IGameBonus>
) {
    fun calculate(
        context: BonusContext
    ): List<Pair<IGameBonus, BonusAward>> {
        return bonuses.mapNotNull { bonus ->
            val award = bonus.calculate(context)

            if (award.xp > 0) {
                bonus to award
            } else {
                null
            }
        }
    }
}