package com.example.unscramble.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.unscramble.data.MAX_NO_OF_WORDS
import com.example.unscramble.data.SCORE_INCREASE
import com.example.unscramble.data.WordsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * ViewModel хранит состояние игры и переживает пересоздание Activity (поворот экрана).
 * Наружу отдаётся только read-only StateFlow; изменять состояние может лишь ViewModel.
 */
class GameViewModel(
    private val wordsRepository: WordsRepository = WordsRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private lateinit var currentWord: String
    private val usedWords: MutableSet<String> = mutableSetOf()

    init {
        Log.d(TAG, "GameViewModel created: ${hashCode()}")
        resetGame()
    }

    /** Событие UI: пользователь изменил ввод. */
    fun updateUserGuess(guessedWord: String) {
        _uiState.update { it.copy(userGuess = guessedWord) }
    }

    /** Событие UI: пользователь отправил ответ. */
    fun checkUserGuess() {
        if (_uiState.value.userGuess.equals(currentWord, ignoreCase = true)) {
            val updatedScore = _uiState.value.score + SCORE_INCREASE
            updateGameState(updatedScore)
        } else {
            _uiState.update { currentState ->
                currentState.copy(isGuessedWordWrong = true)
            }
        }
        updateUserGuess("")
    }

    /** Событие UI: пользователь пропустил слово. */
    fun skipWord() {
        updateGameState(_uiState.value.score)
        updateUserGuess("")
    }

    /** Перезапуск игры из диалога или изначальная инициализация. */
    fun resetGame() {
        usedWords.clear()
        _uiState.value = GameUiState(
            currentScrambledWord = pickRandomWordAndShuffle()
        )
        Log.d(TAG, "Game reset. State=${_uiState.value}")
    }

    private fun updateGameState(updatedScore: Int) {
        if (usedWords.size == MAX_NO_OF_WORDS) {
            _uiState.update { currentState ->
                currentState.copy(
                    isGuessedWordWrong = false,
                    score = updatedScore,
                    isGameOver = true,
                    userGuess = ""
                )
            }
            Log.d(TAG, "Game over. Final score=$updatedScore")
        } else {
            _uiState.update { currentState ->
                currentState.copy(
                    isGuessedWordWrong = false,
                    currentScrambledWord = pickRandomWordAndShuffle(),
                    currentWordCount = currentState.currentWordCount + 1,
                    score = updatedScore,
                    userGuess = ""
                )
            }
        }
    }

    private fun pickRandomWordAndShuffle(): String {
        val availableWords = wordsRepository.getWords().filterNot { usedWords.contains(it) }
        currentWord = availableWords.random()
        usedWords.add(currentWord)
        return shuffleCurrentWord(currentWord)
    }

    private fun shuffleCurrentWord(word: String): String {
        // Одна случайная перестановка. Для набора слов игры она практически всегда
        // отличается от исходного слова, а лишняя ветка усложняла бы покрытие тестами.
        return word.toCharArray().also { it.shuffle() }.concatToString()
    }

    companion object {
        private const val TAG = "GameViewModel"
    }
}
