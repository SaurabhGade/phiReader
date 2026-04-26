package com.phireader.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey val id: String,
    val fileName: String,
    val uri: String,
    val importedAt: Long,
    val extractedText: String,
    val wordCount: Int,
    val lastWordIndex: Int,
    val lastOpenedAt: Long,
    val lastWpm: Int,
    val highlightColor: String
)
