package com.example.neatsudoku.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.neatsudoku.data.model.ProgressionData
import com.example.neatsudoku.data.repository.GameProgressRepository
import com.example.neatsudoku.data.repository.ProgressionRepository
import com.example.neatsudoku.domain.model.Difficulty
import com.example.neatsudoku.domain.service.ProgressionService
import com.example.neatsudoku.domain.service.SudokuGameService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID
import com.example.neatsudoku.domain.service.GameTimer

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val gameService = SudokuGameService()
    private val gameTimer = GameTimer()

    // Saves the current puzzle.
    private val progressRepository = GameProgressRepository(application)

    // Saves overall player progression.
    private val progressionRepository = ProgressionRepository(application)
    private val progressionService = ProgressionService(progressionRepository)

    private val _progressionState =
        MutableStateFlow(progressionRepository.load())

    val progressionState: StateFlow<ProgressionData> =
        _progressionState.asStateFlow()

    private val _uiState = MutableStateFlow(
        progressRepository.load() ?: GameUiState()
    )

    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    init {
        gameTimer.restore(_uiState.value.accumulatedTimeMillis)
    }

    private fun updateState(newState: GameUiState) {
        _uiState.value = newState
        progressRepository.save(newState)
    }

    fun startNewGame(difficulty: Difficulty = Difficulty.EASY) {
        val game = gameService.createNewGame(difficulty)

        gameTimer.reset()

        updateState(
            GameUiState(
                game = game,
                difficulty = difficulty,
                gameId = UUID.randomUUID().toString(),
                startedAtMillis = System.currentTimeMillis()
            )
        )
    }

    fun ensureGameExists() {
        recoverPendingReward()

        if (_uiState.value.game == null) {
            startNewGame()
        }
    }

    fun resumeTimer() {
        val state = _uiState.value

        if (state.game == null || state.isWon || state.isGameOver) return

        gameTimer.resume()
    }

    fun pauseTimer() {
        gameTimer.pause()

        val state = _uiState.value

        updateState(
            state.copy(
                accumulatedTimeMillis = gameTimer.elapsedTimeMillis(),
                activeSessionStartedAtMillis = null
            )
        )
    }

    fun elapsedTimeMillis(): Long {
        return gameTimer.elapsedTimeMillis()
    }

    private fun completeGame(state: GameUiState) {
        if (state.rewardClaimed) return

        gameTimer.pause()

        val completedState = state.copy(
            accumulatedTimeMillis = gameTimer.elapsedTimeMillis(),
            activeSessionStartedAtMillis = null
        )

        updateState(completedState)

        val elapsedSeconds = completedState.accumulatedTimeMillis / 1000L

        val result = progressionService.awardCompletedGame(
            gameId = state.gameId,
            difficulty = state.difficulty,
            elapsedSeconds = elapsedSeconds,
            usedPencilNotes = state.usedPencilNotes,
            mistakes = state.mistakes
        )

        _progressionState.value = progressionRepository.load()

        updateState(
            completedState.copy(
                rewardClaimed = true,
                earnedXp = result.awardedXp,
                xpReward = result.xpReward
            )
        )
    }

    private fun recoverPendingReward() {
        val state = _uiState.value

        if (state.isWon && !state.rewardClaimed) {
            completeGame(state)
        }
    }

    fun selectCell(row: Int, column: Int) {
        val state = _uiState.value

        if (state.isWon || state.isGameOver) return

        updateState(
            state.copy(
                selectedRow = row,
                selectedColumn = column
            )
        )
    }

    fun setCellValue(
        row: Int,
        column: Int,
        value: Int,
        autoRemovePencilNotes: Boolean = false
    ) {
        val state = _uiState.value
        val game = state.game ?: return

        // Check whether this move is allowed.
        fun isMoveAllowed(): Boolean {
            if (state.isWon || state.isGameOver) return false

            val cell = game.board.cells[row][column]
            val correctValue = game.solution.cells[row][column].value

            if (cell.isGiven || cell.value == correctValue) return false

            if ((row to column) in state.incorrectCells) {
                if (state.isPencilMode || cell.value != value) return false
            }

            return true
        }

        if (!isMoveAllowed()) return

        val cell = game.board.cells[row][column]
        val correctValue = game.solution.cells[row][column].value

        val updatedValue = if (
            !state.isPencilMode && cell.value == value
        ) {
            null
        } else {
            value
        }

        val isCorrect = updatedValue == null ||
                updatedValue == correctValue

        // Update the selected cell and its pencil marks.
        fun updateSelectedCell(cells: List<List<com.example.neatsudoku.domain.model.SudokuCell>>) =
            cells.mapIndexed { r, rowCells ->
                rowCells.mapIndexed { c, currentCell ->
                    if (r == row && c == column) {
                        if (state.isPencilMode) {
                            val marks = currentCell.pencilMarks.toMutableSet()

                            if (value in marks) {
                                marks.remove(value)
                            } else {
                                marks.add(value)
                            }

                            currentCell.copy(pencilMarks = marks)
                        } else {
                            currentCell.copy(
                                value = updatedValue,
                                pencilMarks = emptySet()
                            )
                        }
                    } else {
                        currentCell
                    }
                }
            }

        // Remove the entered number from notes in the same row, column and box.
        fun removeRelatedPencilNotes(
            cells: List<List<com.example.neatsudoku.domain.model.SudokuCell>>
        ) = cells.mapIndexed { r, rowCells ->
            rowCells.mapIndexed { c, currentCell ->
                val isSameCell = r == row && c == column
                val isSameRow = r == row
                val isSameColumn = c == column
                val isSameBox =
                    r / 3 == row / 3 && c / 3 == column / 3

                if (
                    !isSameCell &&
                    currentCell.value == null &&
                    (isSameRow || isSameColumn || isSameBox)
                ) {
                    currentCell.copy(
                        pencilMarks = currentCell.pencilMarks - updatedValue!!
                    )
                } else {
                    currentCell
                }
            }
        }

        var updatedCells = updateSelectedCell(game.board.cells)

        if (
            autoRemovePencilNotes &&
            !state.isPencilMode &&
            updatedValue != null
        ) {
            updatedCells = removeRelatedPencilNotes(updatedCells)
        }

        val updatedBoard = game.board.copy(cells = updatedCells)

        // Update mistake tracking.
        val updatedIncorrectCells = state.incorrectCells.toMutableSet()
        var updatedMistakes = state.mistakes

        if (!state.isPencilMode) {
            if (isCorrect) {
                updatedIncorrectCells.remove(row to column)
            } else {
                updatedIncorrectCells.add(row to column)
                updatedMistakes++
            }
        }

        val isGameOver =
            updatedMistakes > state.difficulty.allowedMistakes

        // Check whether every cell matches the solution.
        val isWon = !isGameOver &&
                updatedBoard.cells.flatten().all { currentCell ->
                    currentCell.value ==
                            game.solution.cells[currentCell.row][currentCell.column].value
                }

        val addedPencilNote = state.isPencilMode &&
                updatedCells[row][column].pencilMarks != cell.pencilMarks

        val updatedState = state.copy(
            game = game.copy(board = updatedBoard),
            incorrectCells = updatedIncorrectCells,
            mistakes = updatedMistakes,
            isWon = isWon,
            isGameOver = isGameOver,
            usedPencilNotes = state.usedPencilNotes || addedPencilNote
        )

        // Handle the result of the move.
        when {
            updatedState.isWon -> {
                completeGame(updatedState)
            }

            updatedState.isGameOver -> {
                gameTimer.pause()
                progressionRepository.resetWinStreak()

                updateState(
                    updatedState.copy(
                        accumulatedTimeMillis = gameTimer.elapsedTimeMillis(),
                        activeSessionStartedAtMillis = null
                    )
                )
            }

            else -> {
                updateState(updatedState)
            }
        }
    }

    fun togglePencilMode() {
        val state = _uiState.value

        if (state.isWon || state.isGameOver) return

        updateState(
            state.copy(
                isPencilMode = !state.isPencilMode
            )
        )
    }
}