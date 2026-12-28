package com.example.neatsudoku.domain.bonus

interface IGameBonus {
    val id: String

    fun calculate(context: BonusContext): BonusAward
}