package com.example.neatsudoku.domain.service

import com.example.neatsudoku.data.model.GameReward
import com.example.neatsudoku.data.model.RewardResult
import com.example.neatsudoku.data.repository.ProgressionRepository
import com.example.neatsudoku.domain.model.Difficulty
import com.example.neatsudoku.domain.model.XpReward
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ProgressionService(
    private val progressionRepository: ProgressionRepository
) {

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

        val targetSeconds = when (difficulty) {
            Difficulty.EASY -> 10 * 60L
            Difficulty.MEDIUM -> 20 * 60L
            Difficulty.HARD -> 30 * 60L
            Difficulty.EXPERT -> 45 * 60L
        }

        val timeBonus = when {
            elapsedSeconds < targetSeconds -> baseXp * 30 / 100
            elapsedSeconds < targetSeconds * 3 / 2 -> baseXp * 15 / 100
            else -> 0
        }

        val noNotesBonus = if (!usedPencilNotes) 25 else 0
        val noMistakesBonus = if (mistakes == 0) 30 else 0

        // The daily bonus is awarded only on the first win of the date.
        val isFirstWinToday = progression.lastWinDate != today
        val dailyBonus = if (isFirstWinToday) 50 else 0

        val xpReward = XpReward(
            baseXp = baseXp,
            timeBonusXp = timeBonus,
            noNotesBonusXp = noNotesBonus,
            noMistakesBonusXp = noMistakesBonus,
            firstWinBonusXp = dailyBonus,
            elapsedSeconds = elapsedSeconds,
            newAchievements = emptySet()
        )

        val reward = GameReward(
            gameId = gameId,
            xp = xpReward.totalXp,
            achievementsUnlocked = emptySet(),
            winDate = today
        )

        val result = progressionRepository.addReward(reward)

        return result.copy(xpReward = xpReward)
    }
}