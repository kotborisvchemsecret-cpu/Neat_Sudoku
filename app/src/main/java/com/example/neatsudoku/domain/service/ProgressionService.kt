package com.example.neatsudoku.domain.service

import com.example.neatsudoku.data.model.GameReward
import com.example.neatsudoku.data.model.RewardResult
import com.example.neatsudoku.data.repository.ProgressionRepository
import com.example.neatsudoku.domain.bonus.BonusCalculator
import com.example.neatsudoku.domain.bonus.BonusContext
import com.example.neatsudoku.domain.bonus.DailyWinMultiplier
import com.example.neatsudoku.domain.bonus.NoMistakesBonus
import com.example.neatsudoku.domain.bonus.NoNotesBonus
import com.example.neatsudoku.domain.bonus.TimeBonus
import com.example.neatsudoku.domain.bonus.WinStreakMultiplier
import com.example.neatsudoku.domain.bonus.XpMultiplierCalculator
import com.example.neatsudoku.domain.model.Difficulty
import com.example.neatsudoku.domain.model.XpReward
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ProgressionService(
    private val progressionRepository: ProgressionRepository
) {

    private val bonusCalculator = BonusCalculator(
        listOf(
            TimeBonus(),
            NoNotesBonus(),
            NoMistakesBonus()
        )
    )

    private val multiplierCalculator = XpMultiplierCalculator(
        listOf(
            WinStreakMultiplier(),
            DailyWinMultiplier()
        )
    )

    fun awardCompletedGame(
        gameId: String,
        difficulty: Difficulty,
        elapsedSeconds: Long,
        usedPencilNotes: Boolean,
        mistakes: Int
    ): RewardResult {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            .format(Date())

        val progression = progressionRepository.load()

        val baseXp = when (difficulty) {
            Difficulty.EASY -> 50
            Difficulty.MEDIUM -> 100
            Difficulty.HARD -> 175
            Difficulty.EXPERT -> 275
        }

        val bonusContext = BonusContext(
            difficulty = difficulty,
            baseXp = baseXp,
            elapsedSeconds = elapsedSeconds,
            mistakes = mistakes,
            usedPencilNotes = usedPencilNotes,
            isFirstWinToday = progression.lastWinDate != today,
            currentWinStreak = progression.currentWinStreak
        )

        val ordinaryBonuses = bonusCalculator
            .calculate(bonusContext)
            .map { it.second }

        val subtotal = baseXp + ordinaryBonuses.sumOf { it.xp }

        val multiplierBonuses = multiplierCalculator.calculate(
            initialXp = subtotal,
            context = bonusContext
        )

        val xpReward = XpReward(
            baseXp = baseXp,
            bonuses = ordinaryBonuses + multiplierBonuses,
            elapsedSeconds = elapsedSeconds
        )

        val reward = GameReward(
            gameId = gameId,
            xp = xpReward.totalXp
        )

        val result = progressionRepository.addReward(reward, today)

        return result.copy(xpReward = xpReward)
    }
}