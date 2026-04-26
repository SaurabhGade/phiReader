package com.phireader.ui.screens.config

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phireader.domain.model.Book
import com.phireader.domain.model.UserPreferences
import com.phireader.domain.repository.ReadingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ConfigViewModel(
    private val repository: ReadingRepository,
    private val bookId: String
) : ViewModel() {
    private val _book = MutableStateFlow<Book?>(null)
    val book: StateFlow<Book?> = _book.asStateFlow()

    private val _preferences = MutableStateFlow(UserPreferences(lastWpm = 300, highlightColor = "#FF0000", updatedAt = 0L))
    val preferences: StateFlow<UserPreferences> = _preferences.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getBook(bookId)?.let { _book.value = it }
            repository.observePreferences().collect { prefs -> _preferences.value = prefs }
        }
    }
}
