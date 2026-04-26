package com.phireader.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "preferences")
data class UserPreferencesEntity(
    @PrimaryKey val id: String = "user_preferences",
    val lastWpm: Int,
    val highlightColor: String,
    val updatedAt: Long
)
