package com.example.englishapp.database.model

/**
 * История/текст для чтения
 */
data class StoryEntity(
    val id: Long = 0,
    val title: String,
    val language: String,
    val text: String
)
