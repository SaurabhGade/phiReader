package com.phireader.domain.model

data class Book(
    val id: String,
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
