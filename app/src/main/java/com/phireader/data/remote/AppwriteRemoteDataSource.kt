package com.phireader.data.remote

import io.appwrite.Client
import io.appwrite.Permission
import io.appwrite.Role
import io.appwrite.models.Document
import io.appwrite.services.Account
import io.appwrite.services.Databases

class AppwriteRemoteDataSource(client: Client) {
    private val account = Account(client)
    private val databases = Databases(client)

    suspend fun createAnonymousSession(): Result<String> = runCatching {
        val session = account.createAnonymousSession()
        session.userId
    }

    suspend fun login(email: String, password: String): Result<String> = runCatching {
        val session = account.createEmailPasswordSession(email, password)
        session.userId
    }

    suspend fun register(email: String, password: String, name: String): Result<String> = runCatching {
        val user = account.create(
            userId = io.appwrite.ID.unique(),
            email = email,
            password = password,
            name = name
        )
        // Log in immediately after registration to create a session
        val session = account.createEmailPasswordSession(email, password)
        session.userId
    }

    suspend fun getCurrentUserId(): Result<String> = runCatching {
        account.get().id
    }

    suspend fun syncBookProgress(bookId: String, progressWordIndex: Int, updatedAt: Long): Result<Unit> = runCatching {
        val data = mapOf(
            "type" to "book",
            "progressWordIndex" to progressWordIndex,
            "lastUpdatedAt" to updatedAt,
        )
        databases.createDocument(
            databaseId = AppwriteConfig.DATABASE_ID,
            collectionId = AppwriteConfig.COLLECTION_ID,
            documentId = bookId,
            data = data,
            permissions = listOf(
                Permission.read(Role.any()),
                Permission.write(Role.any()),
            ),
        )
        Unit
    }

    suspend fun updateBookProgress(bookId: String, progressWordIndex: Int, updatedAt: Long): Result<Unit> = runCatching {
        val data = mapOf(
            "type" to "book",
            "progressWordIndex" to progressWordIndex,
            "lastUpdatedAt" to updatedAt,
        )
        databases.updateDocument(
            databaseId = AppwriteConfig.DATABASE_ID,
            collectionId = AppwriteConfig.COLLECTION_ID,
            documentId = bookId,
            data = data,
        )
        Unit
    }

    suspend fun fetchBookProgress(): Result<List<RemoteBookProgress>> = runCatching {
        val response = databases.listDocuments(AppwriteConfig.DATABASE_ID, AppwriteConfig.COLLECTION_ID)
        response.documents.mapNotNull { parseBookProgress(it) }
    }

    suspend fun syncPreferences(userId: String, lastWpm: Int, highlightColor: String, updatedAt: Long): Result<Unit> = runCatching {
        val data = mapOf(
            "type" to "preferences",
            "lastWpm" to lastWpm,
            "highlightColor" to highlightColor,
            "updatedAt" to updatedAt,
        )
        databases.createDocument(
            databaseId = AppwriteConfig.DATABASE_ID,
            collectionId = AppwriteConfig.COLLECTION_ID,
            documentId = userId,
            data = data,
            permissions = listOf(
                Permission.read(Role.any()),
                Permission.write(Role.any()),
            ),
        )
        Unit
    }

    suspend fun updatePreferences(userId: String, lastWpm: Int, highlightColor: String, updatedAt: Long): Result<Unit> = runCatching {
        val data = mapOf(
            "type" to "preferences",
            "lastWpm" to lastWpm,
            "highlightColor" to highlightColor,
            "updatedAt" to updatedAt,
        )
        databases.updateDocument(
            databaseId = AppwriteConfig.DATABASE_ID,
            collectionId = AppwriteConfig.COLLECTION_ID,
            documentId = userId,
            data = data,
        )
        Unit
    }

    suspend fun fetchPreferences(userId: String): Result<RemotePreferences> = runCatching {
        val document = databases.getDocument(AppwriteConfig.DATABASE_ID, AppwriteConfig.COLLECTION_ID, userId)
        parsePreferences(document)
    }

    private fun parseBookProgress(document: Document<Map<String, Any>>): RemoteBookProgress? {
        val data = document.data
        val type = data["type"] as? String
        if (type != "book") return null
        val index = (data["progressWordIndex"] as? Number)?.toInt() ?: 0
        val updatedAt = (data["lastUpdatedAt"] as? Number)?.toLong() ?: 0L
        return RemoteBookProgress(document.id, index, updatedAt)
    }

    private fun parsePreferences(document: Document<Map<String, Any>>): RemotePreferences {
        val data = document.data
        val lastWpm = (data["lastWpm"] as? Number)?.toInt() ?: 300
        val highlightColor = data["highlightColor"] as? String ?: "#FF0000"
        val updatedAt = (data["updatedAt"] as? Number)?.toLong() ?: 0L
        return RemotePreferences(lastWpm, highlightColor, updatedAt)
    }
}

data class RemoteBookProgress(val bookId: String, val progressWordIndex: Int, val lastUpdatedAt: Long)

data class RemotePreferences(val lastWpm: Int, val highlightColor: String, val updatedAt: Long)
