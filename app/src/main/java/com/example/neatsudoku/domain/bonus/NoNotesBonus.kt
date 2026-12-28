package com.example.neatsudoku.domain.bonus

class NoNotesBonus : IGameBonus {

    override val id = "no_notes"

    override fun calculate(context: BonusContext): BonusAward {
        return BonusAward(
            xp = if (!context.usedPencilNotes) 25 else 0,
            displayName = "No pencil notes"
        )
    }
}