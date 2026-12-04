package com.example.unscramble.ui

/**
 * Неизменяемое состояние игрового экрана — единственный источник данных для UI.
 * UI только читает это состояние и отправляет события во ViewModel.
 */
data class GameUiState(
    val currentScrambledWord: String = "",
    val currentWordCount: Int = 1,
    val score: Int = 0,
    val isGuessedWordWrong: Boolean = false,
    val isGameOver: Boolean = false,
    val userGuess: String = ""
)
