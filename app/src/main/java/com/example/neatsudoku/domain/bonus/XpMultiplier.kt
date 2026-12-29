package com.example.neatsudoku.domain.bonus

interface XpMultiplier {
    val id: String

    fun calculate(
        currentXp: Int,
        context: BonusContext
    ): BonusAward?
}