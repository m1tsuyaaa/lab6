package com.example.unscramble.ui

import android.app.Activity
import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.unscramble.R

/**
 * Игровой экран. Получает неизменяемое состояние из ViewModel через collectAsState()
 * и отправляет события (ввод, Submit, Skip, Play again) обратно во ViewModel.
 */
@Composable
fun GameScreen(
    modifier: Modifier = Modifier,
    gameViewModel: GameViewModel = viewModel()
) {
    val gameUiState by gameViewModel.uiState.collectAsState()

    DisposableEffect(Unit) {
        Log.d(TAG, "GameScreen entered composition")
        onDispose {
            Log.d(TAG, "GameScreen left composition (ViewModel still alive: ${gameViewModel.hashCode()})")
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Расшифруйте слово, используя все показанные буквы.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        GameStatus(
            wordCount = gameUiState.currentWordCount,
            score = gameUiState.score
        )

        Text(
            text = gameUiState.currentScrambledWord,
            fontSize = 45.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = gameUiState.userGuess,
            onValueChange = gameViewModel::updateUserGuess,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            isError = gameUiState.isGuessedWordWrong,
            label = {
                Text(
                    stringResource(
                        if (gameUiState.isGuessedWordWrong) {
                            R.string.wrong_guess
                        } else {
                            R.string.enter_your_word
                        }
                    )
                )
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { gameViewModel.checkUserGuess() })
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { gameViewModel.checkUserGuess() },
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.submit))
            }
            OutlinedButton(
                onClick = { gameViewModel.skipWord() },
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.skip))
            }
        }

        Text(
            text = "ViewModel #${gameViewModel.hashCode().toString(16)}. " +
                "Поверните экран: hash не изменится, счёт и слово сохранятся.",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    if (gameUiState.isGameOver) {
        FinalScoreDialog(
            score = gameUiState.score,
            onPlayAgain = { gameViewModel.resetGame() }
        )
    }
}

@Composable
private fun GameStatus(
    wordCount: Int,
    score: Int,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.word_count, wordCount),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = stringResource(R.string.score, score),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
private fun FinalScoreDialog(
    score: Int,
    onPlayAgain: () -> Unit
) {
    val activity = LocalContext.current as? Activity
    AlertDialog(
        onDismissRequest = { },
        title = { Text(stringResource(R.string.game_over)) },
        text = { Text(stringResource(R.string.final_score, score)) },
        confirmButton = {
            TextButton(onClick = onPlayAgain) {
                Text(stringResource(R.string.play_again))
            }
        },
        dismissButton = {
            TextButton(onClick = { activity?.finish() }) {
                Text(stringResource(R.string.exit))
            }
        }
    )
}

private const val TAG = "ComposeLifecycle"
