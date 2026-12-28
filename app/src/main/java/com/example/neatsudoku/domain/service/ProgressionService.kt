package com.example.neatsudoku.domain.service

import com.example.neatsudoku.data.model.GameReward
import com.example.neatsudoku.data.model.RewardResult
import com.example.neatsudoku.data.repository.ProgressionRepository
import com.example.neatsudoku.domain.bonus.BonusCalculator
import com.example.neatsudoku.domain.bonus.BonusContext
import com.example.neatsudoku.domain.bonus.FirstWinOfDayBonus
import com.example.neatsudoku.domain.bonus.NoMistakesBonus
import com.example.neatsudoku.domain.bonus.NoNotesBonus
import com.example.neatsudoku.domain.bonus.TimeBonus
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
            NoMistakesBonus(),
            FirstWinOfDayBonus()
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
            isFirstWinToday = progression.lastWinDate != today
        )

        val bonusAwards = bonusCalculator
            .calculate(bonusContext)
            .associate { (bonus, award) ->
                bonus.id to award
            }

        val xpReward = XpReward(
            baseXp = baseXp,
            timeBonusXp = bonusAwards["time_bonus"]?.xp ?: 0,
            noNotesBonusXp = bonusAwards["no_notes"]?.xp ?: 0,
            noMistakesBonusXp = bonusAwards["no_mistakes"]?.xp ?: 0,
            firstWinBonusXp = bonusAwards["first_win_of_day"]?.xp ?: 0,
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