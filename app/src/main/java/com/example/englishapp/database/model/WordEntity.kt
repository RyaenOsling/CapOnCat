package com.example.englishapp.database.model

/**
 * Слово в личном словаре пользователя
 */
data class WordEntity(
    val id: Long = 0,
    val userLogin: String,
    val word: String,
    val translation: String,
    val createdAt: Long = System.currentTimeMillis()
)
