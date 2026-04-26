package com.phireader.reader

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class RSVPEngine(private val coroutineScope: CoroutineScope) {
    private val _currentWord = MutableStateFlow("")
    val currentWord: StateFlow<String> = _currentWord

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying

    private var wordIndex = 0
    private var words: List<String> = emptyList()
    private var intervalMs: Long = 200
    private var engineJob: Job? = null

    fun configure(words: List<String>, wpm: Int, startIndex: Int) {
        this.words = words
        this.wordIndex = startIndex.coerceIn(0, maxOf(0, words.lastIndex))
        updateWpm(wpm)
        _currentWord.value = words.getOrNull(this.wordIndex) ?: ""
    }

    fun updateWpm(wpm: Int) {
        val safeWpm = wpm.coerceIn(1, 1000)
        intervalMs = 60000L / safeWpm
    }

    fun start() {
        if (_isPlaying.value || words.isEmpty()) return
        if (wordIndex >= words.size) wordIndex = 0

        _isPlaying.value = true
        engineJob = coroutineScope.launch {
            try {
                while (isActive && wordIndex < words.size) {
                    _currentWord.value = words[wordIndex]
                    delay(intervalMs)
                    wordIndex++
                }
            } finally {
                _isPlaying.value = false
            }
        }
    }

    fun pause() {
        _isPlaying.value = false
        engineJob?.cancel()
    }

    fun toggle() {
        if (_isPlaying.value) pause() else start()
    }

    fun nextWord() {
        pause()
        if (wordIndex < words.lastIndex) {
            wordIndex++
            _currentWord.value = words[wordIndex]
        }
    }

    fun previousWord() {
        pause()
        if (wordIndex > 0) {
            wordIndex--
            _currentWord.value = words[wordIndex]
        }
    }

    fun setIndex(index: Int) {
        wordIndex = index.coerceIn(0, maxOf(0, words.lastIndex))
        _currentWord.value = words.getOrNull(wordIndex) ?: ""
    }

    fun currentIndex(): Int = wordIndex
    fun totalWords(): Int = words.size
}
