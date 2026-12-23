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
            lastWinDate = preferences.getString(KEY_LAST_WIN_DATE, null)
        )
    }

    /**
     * Persists a reward once per game ID.
     * Calling this again for the same game will not award XP twice.
     */
    @Synchronized
    fun addReward(reward: GameReward): RewardResult {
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

        val achievements = preferences
            .getStringSet(KEY_ACHIEVEMENTS, emptySet())
            ?.toMutableSet() ?: mutableSetOf()

        achievements.addAll(reward.achievementsUnlocked)
        processedGames.add(reward.gameId)

        preferences.edit {
            putInt(KEY_TOTAL_XP, updatedXp)
            putStringSet(KEY_ACHIEVEMENTS, achievements)
            putStringSet(KEY_PROCESSED_GAMES, processedGames)
            putString(KEY_LAST_WIN_DATE, reward.winDate)
            putString(KEY_LAST_REWARD_GAME_ID, reward.gameId)
            putInt(KEY_LAST_REWARD_XP, reward.xp)
        }

        return RewardResult(
            awardedXp = reward.xp,
            totalXp = updatedXp,
            wasAlreadyProcessed = false
        )
    }

    companion object {
        private const val KEY_TOTAL_XP = "total_xp"
        private const val KEY_ACHIEVEMENTS = "achievements"
        private const val KEY_PROCESSED_GAMES = "processed_games"
        private const val KEY_LAST_WIN_DATE = "last_win_date"
        private const val KEY_LAST_REWARD_GAME_ID = "last_reward_game_id"
        private const val KEY_LAST_REWARD_XP = "last_reward_xp"
    }
}