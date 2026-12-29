package com.example.neatsudoku.domain.bonus

class XpMultiplierCalculator(
    private val multipliers: List<XpMultiplier>
) {

    fun calculate(
        initialXp: Int,
        context: BonusContext
    ): List<BonusAward> {
        var currentXp = initialXp
        val awards = mutableListOf<BonusAward>()

        for (multiplier in multipliers) {
            val award = multiplier.calculate(currentXp, context)

            if (award != null && award.xp > 0) {
                awards.add(award)
                currentXp += award.xp
            }
        }

        return awards
    }
}