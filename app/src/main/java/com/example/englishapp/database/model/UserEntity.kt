package com.example.englishapp.database.model

/**
 * Сущность пользователя для таблицы users
 */
data class UserEntity(
    val id: Long = 0,
    val login: String,
    val password: String,
    val nick: String = login,
    val avatarPath: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
