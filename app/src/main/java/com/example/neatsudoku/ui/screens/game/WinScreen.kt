package com.example.neatsudoku.ui.screens.game

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.neatsudoku.data.model.ProgressionData
import com.example.neatsudoku.domain.model.calculateLevelProgress
import com.example.neatsudoku.ui.viewmodel.GameUiState

@Composable
fun WinScreen(
    onPlayAgainClick: () -> Unit,
    onMainMenuClick: () -> Unit,
    progression: ProgressionData,
    gameState: GameUiState
) {
    BackHandler {
        onMainMenuClick()
    }

    val levelProgress = calculateLevelProgress(progression.totalXp)
    val reward = gameState.xpReward

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "🎉 Sudoku Solved!",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text("Congratulations! You completed the puzzle.")

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "+${gameState.earnedXp} XP",
            style = MaterialTheme.typography.headlineLarge
        )

        if (reward != null) {
            Spacer(modifier = Modifier.height(16.dp))

            Text("XP Breakdown", style = MaterialTheme.typography.titleMedium)

            Text("Puzzle completion: +${reward.baseXp} XP")

            if (reward.timeBonusXp > 0) {
                Text("Time bonus: +${reward.timeBonusXp} XP")
            }

            if (reward.noNotesBonusXp > 0) {
                Text("No pencil notes: +${reward.noNotesBonusXp} XP")
            }

            if (reward.noMistakesBonusXp > 0) {
                Text("No mistakes: +${reward.noMistakesBonusXp} XP")
            }

            if (reward.firstWinBonusXp > 0) {
                Text("First win today: +${reward.firstWinBonusXp} XP")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Level ${levelProgress.level}",
            style = MaterialTheme.typography.titleLarge
        )

        Text("${levelProgress.xpIntoLevel} / ${levelProgress.xpForNextLevel} XP")

        Spacer(modifier = Modifier.height(16.dp))

        Text("Total XP: ${progression.totalXp}")

        Spacer(modifier = Modifier.height(32.dp))

        Button(onClick = onPlayAgainClick) {
            Text("Play Again")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(onClick = onMainMenuClick) {
            Text("Main Menu")
        }
    }
}