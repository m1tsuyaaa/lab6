package com.example.unscramble.ui

import com.example.unscramble.data.MAX_NO_OF_WORDS
import com.example.unscramble.data.SCORE_INCREASE
import com.example.unscramble.data.getUnscrambledWord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameViewModelTest {

    private val viewModel = GameViewModel()

    /** Путь успеха: правильное слово увеличивает счёт и сбрасывает флаг ошибки. */
    @Test
    fun gameViewModel_CorrectWordGuessed_ScoreUpdatedAndErrorFlagUnset() {
        var currentGameUiState = viewModel.uiState.value
        val correctPlayerWord = getUnscrambledWord(currentGameUiState.currentScrambledWord)

        viewModel.updateUserGuess(correctPlayerWord)
        viewModel.checkUserGuess()
        currentGameUiState = viewModel.uiState.value

        assertFalse(currentGameUiState.isGuessedWordWrong)
        assertEquals(SCORE_AFTER_FIRST_CORRECT_ANSWER, currentGameUiState.score)
        assertEquals(2, currentGameUiState.currentWordCount)
    }

    /** Путь ошибки: неверное слово выставляет флаг ошибки и не меняет счёт. */
    @Test
    fun gameViewModel_IncorrectGuess_ErrorFlagSet() {
        val currentGameUiState = viewModel.uiState.value
        val wrongWord = "zzz"

        viewModel.updateUserGuess(wrongWord)
        viewModel.checkUserGuess()
        val updatedState = viewModel.uiState.value

        assertTrue(updatedState.isGuessedWordWrong)
        assertEquals(0, updatedState.score)
        assertEquals(currentGameUiState.currentWordCount, updatedState.currentWordCount)
        assertEquals("", updatedState.userGuess)
    }

    /** Граничный случай: после инициализации загружено первое слово. */
    @Test
    fun gameViewModel_Initialization_FirstWordLoaded() {
        val initialState = viewModel.uiState.value

        assertTrue(initialState.currentScrambledWord.isNotBlank())
        assertEquals(1, initialState.currentWordCount)
        assertEquals(0, initialState.score)
        assertFalse(initialState.isGuessedWordWrong)
        assertFalse(initialState.isGameOver)
    }

    /** Граничный случай: после десятого слова игра завершается. */
    @Test
    fun gameViewModel_AllWordsGuessed_UiStateUpdatedCorrectly() {
        var state = viewModel.uiState.value
        var rounds = 0
        while (!state.isGameOver && rounds < MAX_NO_OF_WORDS + 2) {
            val correctPlayerWord = getUnscrambledWord(state.currentScrambledWord)
            viewModel.updateUserGuess(correctPlayerWord)
            viewModel.checkUserGuess()
            state = viewModel.uiState.value
            rounds++
        }

        assertTrue("Игра должна закончиться после $MAX_NO_OF_WORDS слов", state.isGameOver)
        assertEquals(MAX_NO_OF_WORDS, state.currentWordCount)
        assertEquals(MAX_NO_OF_WORDS * SCORE_INCREASE, state.score)
    }

    /** Пропуск слова не меняет счёт, но увеличивает номер слова. */
    @Test
    fun gameViewModel_WordSkipped_ScoreUnchangedAndWordCountIncreased() {
        val initialState = viewModel.uiState.value

        viewModel.skipWord()
        val updatedState = viewModel.uiState.value

        assertEquals(initialState.score, updatedState.score)
        assertEquals(initialState.currentWordCount + 1, updatedState.currentWordCount)
        assertFalse(updatedState.isGuessedWordWrong)
        assertEquals("", updatedState.userGuess)
    }

    /** Перезапуск игры очищает счёт и возвращает первый раунд. */
    @Test
    fun gameViewModel_ResetGame_StateRestored() {
        val firstWord = viewModel.uiState.value.currentScrambledWord
        viewModel.updateUserGuess(getUnscrambledWord(firstWord))
        viewModel.checkUserGuess()
        assertEquals(SCORE_INCREASE, viewModel.uiState.value.score)

        viewModel.resetGame()
        val resetState = viewModel.uiState.value

        assertEquals(0, resetState.score)
        assertEquals(1, resetState.currentWordCount)
        assertFalse(resetState.isGameOver)
        assertTrue(resetState.currentScrambledWord.isNotBlank())
    }

    companion object {
        private const val SCORE_AFTER_FIRST_CORRECT_ANSWER = SCORE_INCREASE
    }
}
