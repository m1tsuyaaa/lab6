package com.example.unscramble.data

/**
 * Слова для игры Unscramble и игровые константы.
 * Список используется репозиторием как единственный источник истины для набора слов.
 */
val allWords: List<String> = listOf(
    "android",
    "compose",
    "activity",
    "lifecycle",
    "viewmodel",
    "kotlin",
    "coroutine",
    "stateflow",
    "repository",
    "navigation",
    "recomposition",
    "architecture",
    "immutable",
    "collector"
)

const val SCORE_INCREASE = 20
const val MAX_NO_OF_WORDS = 10
