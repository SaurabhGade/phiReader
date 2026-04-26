package com.phireader.ui.screens.reader

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phireader.domain.model.Book
import com.phireader.domain.repository.ReadingRepository
import com.phireader.reader.RSVPEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ReaderViewModel(
    private val repository: ReadingRepository,
    private val bookId: String,
    startPage: Int,
    initialWpm: Int
) : ViewModel() {
    private val engine = RSVPEngine(viewModelScope)

    private val _book = MutableStateFlow<Book?>(null)
    val book: StateFlow<Book?> = _book.asStateFlow()

    val currentWord: StateFlow<String> = engine.currentWord
    val isPlaying: StateFlow<Boolean> = engine.isPlaying

    private val _highlightColor = MutableStateFlow("#FF0000")
    val highlightColor: StateFlow<String> = _highlightColor.asStateFlow()

    private val _textSize = MutableStateFlow(56f)
    val textSize: StateFlow<Float> = _textSize.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getBook(bookId)?.let { loadedBook ->
                _book.value = loadedBook
                val words = splitWords(loadedBook.extractedText)
                val targetIndex = if (startPage > 0) {
                    ((startPage - 1) * 250).coerceAtMost(words.lastIndex)
                } else {
                    loadedBook.lastWordIndex.coerceAtMost(words.lastIndex)
                }
                engine.configure(words, initialWpm, targetIndex)
                _highlightColor.value = loadedBook.highlightColor
            }
        }
    }

    fun togglePlayPause() {
        engine.toggle()
    }

    fun next() {
        engine.nextWord()
    }

    fun previous() {
        engine.previousWord()
    }

    fun setTextSize(value: Float) {
        _textSize.value = value
    }

    fun setWpm(wpm: Int) {
        engine.updateWpm(wpm)
    }

    fun saveProgress() {
        val book = _book.value ?: return
        viewModelScope.launch {
            repository.updateBookProgress(book.id, engine.currentIndex(), book.lastWpm)
        }
    }

    private fun splitWords(text: String): List<String> {
        return text.split(Regex("\\s+"))
            .map { it.trim() }
            .filter { it.isNotEmpty() }
    }
}
