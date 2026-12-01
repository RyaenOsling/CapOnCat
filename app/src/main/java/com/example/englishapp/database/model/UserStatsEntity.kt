package com.example.englishapp.database.model

/**
 * Глобальная статистика пользователя (алмазы, серия дней, активный курс)
 */
data class UserStatsEntity(
    val userLogin: String,
    val activeCourseId: Int = -1,
    val gems: Int = 0,
    val streak: Int = 0
)
