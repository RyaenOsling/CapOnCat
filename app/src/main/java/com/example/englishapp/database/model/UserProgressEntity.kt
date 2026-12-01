package com.example.englishapp.database.model

/**
 * Прогресс пользователя по языку (XP и лучший результат)
 */
data class UserProgressEntity(
    val id: Long = 0,
    val userLogin: String,
    val language: String,
    val xp: Int = 0,
    val bestScore: Int = -1
)
