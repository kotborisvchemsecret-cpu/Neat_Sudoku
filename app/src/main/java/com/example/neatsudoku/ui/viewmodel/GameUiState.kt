package com.example.neatsudoku.ui.viewmodel

import com.example.neatsudoku.domain.model.Difficulty
import com.example.neatsudoku.domain.model.SudokuGame
import java.util.UUID
import com.example.neatsudoku.domain.model.XpReward

data class GameUiState(
    val game: SudokuGame? = null,
    val difficulty: Difficulty = Difficulty.EASY,
    val isWon: Boolean = false,
    val isGameOver: Boolean = false,
    val mistakes: Int = 0,
    val selectedRow: Int? = null,
    val selectedColumn: Int? = null,
    val incorrectCells: Set<Pair<Int, Int>> = emptySet(),
    val isPencilMode: Boolean = false,
    val gameId: String = UUID.randomUUID().toString(),
    val startedAtMillis: Long = System.currentTimeMillis(),
    val accumulatedTimeMillis: Long = 0L,
    val activeSessionStartedAtMillis: Long? = null,
    val usedPencilNotes: Boolean = false,
    val rewardClaimed: Boolean = false,
    val earnedXp: Int = 0,
    val xpReward: XpReward? = null
)