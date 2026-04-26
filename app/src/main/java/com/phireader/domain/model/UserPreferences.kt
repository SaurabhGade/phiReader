package com.phireader.domain.model

data class UserPreferences(
    val lastWpm: Int,
    val highlightColor: String,
    val updatedAt: Long
)
