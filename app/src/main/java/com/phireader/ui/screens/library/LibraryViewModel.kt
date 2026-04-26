package com.phireader.ui.screens.library

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phireader.data.BookParser
import com.phireader.domain.model.Book
import com.phireader.domain.model.UserPreferences
import com.phireader.domain.repository.ReadingRepository
import com.phireader.domain.repository.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LibraryViewModel(private val repository: ReadingRepository) : ViewModel() {
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    val books: StateFlow<List<Book>> = repository.observeBooks()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val preferences: StateFlow<UserPreferences> = repository.observePreferences()
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserPreferences(lastWpm = 300, highlightColor = "#FF0000", updatedAt = 0L))

    init {
        loadUser()
    }

    fun loadUser() {
        viewModelScope.launch {
            repository.getCurrentUser().onSuccess {
                _currentUser.value = it
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout().onSuccess {
                _currentUser.value = null
            }
        }
    }

    fun importBook(context: Context, uri: Uri, fileName: String, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            val book = BookParser.parseBook(context, uri, fileName)
            if (book != null) {
                repository.addBook(book)
                onComplete(true)
            } else {
                onComplete(false)
            }
        }
    }

    fun updatePreferences(lastWpm: Int, highlightColor: String) {
        viewModelScope.launch {
            repository.updatePreferences(lastWpm, highlightColor)
        }
    }

    fun syncData(userId: String) {
        viewModelScope.launch {
            repository.syncRemoteData(userId)
        }
    }
}
