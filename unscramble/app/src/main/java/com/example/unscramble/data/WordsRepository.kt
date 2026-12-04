package com.example.unscramble.data

/** Источник данных о словах. Может быть локальным, сетевым или тестовым. */
interface WordsDataSource {
    fun loadWords(): List<String>
}

/** Локальный источник: заранее подготовленный список слов. */
class LocalWordsDataSource : WordsDataSource {
    override fun loadWords(): List<String> = allWords
}

/**
 * Репозиторий слов — SSOT для набора слов игры.
 * ViewModel не знает, откуда пришли слова, и не может изменить список напрямую.
 */
class WordsRepository(
    private val dataSource: WordsDataSource = LocalWordsDataSource()
) {
    private val cachedWords: List<String> by lazy {
        dataSource.loadWords()
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
    }

    fun getWords(): List<String> = cachedWords
}
