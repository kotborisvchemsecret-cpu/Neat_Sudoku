
package com.example.neatsudoku.ui.screens.game

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.neatsudoku.data.model.ProgressionData
import com.example.neatsudoku.domain.model.calculateLevelProgress
import com.example.neatsudoku.ui.viewmodel.GameUiState
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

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

    val startingXp = (progression.totalXp - gameState.earnedXp)
        .coerceAtLeast(0)

    val animatedXp = remember(gameState.gameId) {
        Animatable(startingXp.toFloat())
    }

    var activeReward by remember(gameState.gameId) {
        mutableStateOf<Pair<String, Int>?>(null)
    }

    val reward = gameState.xpReward

    val rewardSteps = if (reward != null) {
        listOf(
            "Puzzle completion" to reward.baseXp,
            "Time bonus" to reward.timeBonusXp,
            "No pencil notes" to reward.noNotesBonusXp,
            "No mistakes" to reward.noMistakesBonusXp,
            "First win today" to reward.firstWinBonusXp
        ).filter { it.second > 0 }
    } else {
        emptyList()
    }

    LaunchedEffect(gameState.gameId) {
        for (step in rewardSteps) {
            activeReward = step

            animatedXp.animateTo(
                targetValue = animatedXp.value + step.second,
                animationSpec = tween(durationMillis = 1000)
            )

            delay(400.milliseconds)
            activeReward = null
            delay(200.milliseconds)
        }
    }

    val levelProgress = calculateLevelProgress(
        animatedXp.value.roundToInt()
    )

    val progressFraction =
        levelProgress.xpIntoLevel.toFloat() /
                levelProgress.xpForNextLevel.toFloat()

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

        Spacer(modifier = Modifier.height(20.dp))

        if (activeReward != null) {
            Text(
                text = "${activeReward!!.first}: +${activeReward!!.second} XP",
                style = MaterialTheme.typography.titleMedium
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Level ${levelProgress.level}",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(8.dp))

        LinearProgressIndicator(
            progress = { progressFraction },
            modifier = Modifier.fillMaxWidth(0.75f),
            gapSize = 0.dp,
            drawStopIndicator = {}
        )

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
