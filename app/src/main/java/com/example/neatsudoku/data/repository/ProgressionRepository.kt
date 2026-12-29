package com.example.neatsudoku.data.repository

import android.content.Context
import androidx.core.content.edit
import com.example.neatsudoku.data.model.GameReward
import com.example.neatsudoku.data.model.ProgressionData
import com.example.neatsudoku.data.model.RewardResult

class ProgressionRepository(context: Context) {

    private val preferences = context.applicationContext
        .getSharedPreferences("sudoku_progression", Context.MODE_PRIVATE)

    @Synchronized
    fun load(): ProgressionData {
        return ProgressionData(
            totalXp = preferences.getInt(KEY_TOTAL_XP, 0),
            unlockedAchievements = preferences
                .getStringSet(KEY_ACHIEVEMENTS, emptySet())
                ?.toSet() ?: emptySet(),
            lastWinDate = preferences.getString(KEY_LAST_WIN_DATE, null),
            currentWinStreak = preferences.getInt(KEY_CURRENT_WIN_STREAK, 0)
        )
    }

    /**
     * Persists a reward once per game ID.
     * Increments the win streak only for a newly processed game.
     */
    @Synchronized
    fun addReward(reward: GameReward, winDate: String): RewardResult {
        val processedGames = preferences
            .getStringSet(KEY_PROCESSED_GAMES, emptySet())
            ?.toMutableSet() ?: mutableSetOf()

        val currentXp = preferences.getInt(KEY_TOTAL_XP, 0)

        if (reward.gameId in processedGames) {
            val previousReward = if (
                preferences.getString(KEY_LAST_REWARD_GAME_ID, null) == reward.gameId
            ) {
                preferences.getInt(KEY_LAST_REWARD_XP, 0)
            } else {
                0
            }

            return RewardResult(
                awardedXp = previousReward,
                totalXp = currentXp,
                wasAlreadyProcessed = true
            )
        }

        val updatedXp = currentXp + reward.xp

        val updatedWinStreak = (
                preferences.getInt(KEY_CURRENT_WIN_STREAK, 0) + 1
                ).coerceAtMost(10)

        processedGames.add(reward.gameId)

        preferences.edit {
            putInt(KEY_TOTAL_XP, updatedXp)
            putStringSet(KEY_PROCESSED_GAMES, processedGames)
            putString(KEY_LAST_WIN_DATE, winDate)
            putInt(KEY_CURRENT_WIN_STREAK, updatedWinStreak)
            putString(KEY_LAST_REWARD_GAME_ID, reward.gameId)
            putInt(KEY_LAST_REWARD_XP, reward.xp)
        }

        return RewardResult(
            awardedXp = reward.xp,
            totalXp = updatedXp,
            wasAlreadyProcessed = false
        )
    }

    @Synchronized
    fun resetWinStreak() {
        preferences.edit {
            putInt(KEY_CURRENT_WIN_STREAK, 0)
        }
    }

    companion object {
        private const val KEY_TOTAL_XP = "total_xp"
        private const val KEY_ACHIEVEMENTS = "achievements"
        private const val KEY_PROCESSED_GAMES = "processed_games"
        private const val KEY_LAST_WIN_DATE = "last_win_date"
        private const val KEY_CURRENT_WIN_STREAK = "current_win_streak"
        private const val KEY_LAST_REWARD_GAME_ID = "last_reward_game_id"
        private const val KEY_LAST_REWARD_XP = "last_reward_xp"
    }
}