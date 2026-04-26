package com.phireader.domain.repository

import com.phireader.domain.model.Book
import com.phireader.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface ReadingRepository {
    fun observeBooks(): Flow<List<Book>>
    fun observePreferences(): Flow<UserPreferences>
    suspend fun getBook(bookId: String): Book?
    suspend fun addBook(book: Book)
    suspend fun updateBookProgress(bookId: String, wordIndex: Int, wpm: Int)
    suspend fun updateBookHighlightColor(bookId: String, color: String)
    suspend fun updatePreferences(lastWpm: Int, highlightColor: String)
    suspend fun syncRemoteData(userId: String)
    suspend fun login(email: String, password: String): Result<String>
    suspend fun register(email: String, password: String, name: String): Result<String>
    suspend fun logout(): Result<Unit>
    suspend fun getCurrentUser(): Result<User?>
    suspend fun ensureAnonymousSession(): Result<String>
}

data class User(val id: String, val name: String, val email: String)
