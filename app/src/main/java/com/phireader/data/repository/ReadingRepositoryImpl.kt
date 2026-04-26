package com.phireader.data.repository

import com.phireader.data.local.AppDatabase
import com.phireader.data.local.entity.BookEntity
import com.phireader.data.local.entity.UserPreferencesEntity
import com.phireader.data.remote.AppwriteRemoteDataSource
import com.phireader.domain.model.Book
import com.phireader.domain.model.UserPreferences
import com.phireader.domain.repository.ReadingRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class ReadingRepositoryImpl(
    private val database: AppDatabase,
    private val remoteDataSource: AppwriteRemoteDataSource,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ReadingRepository {
    override fun observeBooks(): Flow<List<Book>> {
        return database.bookDao().observeBooks().map { it.map(::mapToDomain) }
    }

    override fun observePreferences(): Flow<UserPreferences> {
        return database.preferencesDao().observePreferences().map { entity ->
            entity?.toDomain() ?: UserPreferences(lastWpm = 300, highlightColor = "#FF0000", updatedAt = 0L)
        }
    }

    override suspend fun getBook(bookId: String): Book? = withContext(ioDispatcher) {
        database.bookDao().getBook(bookId)?.let(::mapToDomain)
    }

    override suspend fun addBook(book: Book) = withContext(ioDispatcher) {
        database.bookDao().insertBook(book.toEntity())
    }

    override suspend fun updateBookProgress(bookId: String, wordIndex: Int, wpm: Int) = withContext(ioDispatcher) {
        val timestamp = System.currentTimeMillis()
        database.bookDao().updateProgress(bookId, wordIndex, timestamp, wpm)
    }

    override suspend fun updateBookHighlightColor(bookId: String, color: String) = withContext(ioDispatcher) {
        val existing = database.bookDao().getBook(bookId) ?: return@withContext
        database.bookDao().updateBook(existing.copy(highlightColor = color))
    }

    override suspend fun updatePreferences(lastWpm: Int, highlightColor: String) = withContext(ioDispatcher) {
        val updated = UserPreferencesEntity(
            lastWpm = lastWpm,
            highlightColor = highlightColor,
            updatedAt = System.currentTimeMillis()
        )
        database.preferencesDao().upsertPreferences(updated)
    }

    override suspend fun syncRemoteData(userId: String) = withContext(ioDispatcher) {
        val localPrefs = database.preferencesDao().getPreferences()
        localPrefs?.let {
            remoteDataSource.runCatching {
                updatePreferences(userId, it.lastWpm, it.highlightColor, it.updatedAt)
            }
        }

        val remotePrefsResult = remoteDataSource.fetchPreferences(userId)
        remotePrefsResult.onSuccess { remotePrefs ->
            val local = database.preferencesDao().getPreferences()
            if (local == null || remotePrefs.updatedAt > local.updatedAt) {
                database.preferencesDao().upsertPreferences(
                    UserPreferencesEntity(
                        lastWpm = remotePrefs.lastWpm,
                        highlightColor = remotePrefs.highlightColor,
                        updatedAt = remotePrefs.updatedAt
                    )
                )
            }
        }

        val localBooks = database.bookDao().getAllBooks()
        localBooks.forEach { book ->
            remoteDataSource.updateBookProgress(
                book.id,
                book.lastWordIndex,
                book.lastOpenedAt
            )
        }
    }

    override suspend fun login(email: String, password: String): Result<String> = withContext(ioDispatcher) {
        remoteDataSource.login(email, password)
    }

    override suspend fun register(email: String, password: String, name: String): Result<String> = withContext(ioDispatcher) {
        remoteDataSource.register(email, password, name)
    }

    override suspend fun ensureAnonymousSession(): Result<String> = withContext(ioDispatcher) {
        remoteDataSource.createAnonymousSession()
    }

    private fun mapToDomain(entity: BookEntity): Book {
        return Book(
            id = entity.id,
            fileName = entity.fileName,
            uri = entity.uri,
            importedAt = entity.importedAt,
            extractedText = entity.extractedText,
            wordCount = entity.wordCount,
            lastWordIndex = entity.lastWordIndex,
            lastOpenedAt = entity.lastOpenedAt,
            lastWpm = entity.lastWpm,
            highlightColor = entity.highlightColor
        )
    }

    private fun Book.toEntity(): BookEntity {
        return BookEntity(
            id = id,
            fileName = fileName,
            uri = uri,
            importedAt = importedAt,
            extractedText = extractedText,
            wordCount = wordCount,
            lastWordIndex = lastWordIndex,
            lastOpenedAt = lastOpenedAt,
            lastWpm = lastWpm,
            highlightColor = highlightColor
        )
    }

    private fun UserPreferencesEntity.toDomain(): UserPreferences {
        return UserPreferences(
            lastWpm = lastWpm,
            highlightColor = highlightColor,
            updatedAt = updatedAt
        )
    }
}
