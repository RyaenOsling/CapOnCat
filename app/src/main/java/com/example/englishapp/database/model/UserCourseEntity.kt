package com.example.englishapp.database.model

/**
 * Подписка пользователя на курс
 */
data class UserCourseEntity(
    val id: Int = 0,
    val userLogin: String,
    val courseId: String,
    val xp: Int = 0,
    val currentLessonId: Int = 1
)
