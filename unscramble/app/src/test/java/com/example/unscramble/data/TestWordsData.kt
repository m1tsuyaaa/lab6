package com.example.unscramble.data

/**
 * Тестовый помощник: находит исходное слово по перемешанному.
 * Не изменяет продакшн-код приложения.
 */
fun getUnscrambledWord(scrambledWord: String): String {
    val scrambledLetters = scrambledWord.toCharArray().sorted()
    return allWords.first { word ->
        word.length == scrambledWord.length &&
            word.toCharArray().sorted() == scrambledLetters
    }
}
