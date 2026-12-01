package com.example.englishapp.database.dao

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import com.example.englishapp.UserCourse

class UserCourseDao(private val dbProvider: () -> SQLiteDatabase) {

    private val db get() = dbProvider()

    fun getEnrolled(login: String): List<UserCourse> {
        val list = mutableListOf<UserCourse>()
        val cursor = db.query(
            "user_courses",
            arrayOf("id", "user_login", "course_id", "xp", "current_lesson_id"),
            "user_login = ?",
            arrayOf(login),
            null, null, "id ASC"
        )
        while (cursor.moveToNext()) {
            list.add(
                UserCourse(
                    id = cursor.getInt(0),
                    userId = cursor.getString(1),
                    courseId = cursor.getString(2),
                    xp = cursor.getInt(3),
                    currentLessonId = cursor.getInt(4)
                )
            )
        }
        cursor.close()
        return list
    }

    fun findEnrolled(login: String, courseId: String): UserCourse? {
        val cursor = db.query(
            "user_courses",
            arrayOf("id", "user_login", "course_id", "xp", "current_lesson_id"),
            "user_login = ? AND course_id = ?",
            arrayOf(login, courseId),
            null, null, null
        )
        var uc: UserCourse? = null
        if (cursor.moveToFirst()) {
            uc = UserCourse(
                id = cursor.getInt(0),
                userId = cursor.getString(1),
                courseId = cursor.getString(2),
                xp = cursor.getInt(3),
                currentLessonId = cursor.getInt(4)
            )
        }
        cursor.close()
        return uc
    }

    fun getById(ucId: Int): UserCourse? {
        val cursor = db.query(
            "user_courses",
            arrayOf("id", "user_login", "course_id", "xp", "current_lesson_id"),
            "id = ?",
            arrayOf(ucId.toString()),
            null, null, null
        )
        var uc: UserCourse? = null
        if (cursor.moveToFirst()) {
            uc = UserCourse(
                id = cursor.getInt(0),
                userId = cursor.getString(1),
                courseId = cursor.getString(2),
                xp = cursor.getInt(3),
                currentLessonId = cursor.getInt(4)
            )
        }
        cursor.close()
        return uc
    }

    fun enroll(login: String, courseId: String): UserCourse {
        val existing = findEnrolled(login, courseId)
        if (existing != null) return existing

        val values = ContentValues().apply {
            put("user_login", login)
            put("course_id", courseId)
            put("xp", 0)
            put("current_lesson_id", 1)
        }
        val id = db.insert("user_courses", null, values)
        return UserCourse(
            id = id.toInt(),
            userId = login,
            courseId = courseId,
            xp = 0,
            currentLessonId = 1
        )
    }

    fun getActiveUcId(login: String): Int {
        val cursor = db.query(
            "user_stats",
            arrayOf("active_course_id"),
            "user_login = ?",
            arrayOf(login),
            null, null, null
        )
        var id = -1
        if (cursor.moveToFirst()) {
            id = cursor.getInt(0)
        }
        cursor.close()
        return id
    }

    fun setActiveUcId(login: String, ucId: Int) {
        val values = ContentValues().apply {
            put("user_login", login)
            put("active_course_id", ucId)
        }
        val rows = db.update("user_stats", values, "user_login = ?", arrayOf(login))
        if (rows == 0) {
            values.put("gems", 0)
            values.put("streak", 0)
            db.insert("user_stats", null, values)
        }
    }

    fun getActiveCourse(login: String): UserCourse? {
        val activeId = getActiveUcId(login)
        return if (activeId < 0) null else getById(activeId)
    }

    fun addCourseXp(ucId: Int, amount: Int) {
        db.execSQL(
            "UPDATE user_courses SET xp = xp + ? WHERE id = ?",
            arrayOf(amount, ucId)
        )
    }

    fun setLesson(ucId: Int, lessonId: Int) {
        val values = ContentValues().apply {
            put("current_lesson_id", lessonId)
        }
        db.update("user_courses", values, "id = ?", arrayOf(ucId.toString()))
    }

    fun unenroll(login: String, ucId: Int): Boolean {
        val enrolled = getEnrolled(login)
        if (enrolled.size <= 1) {
            // Запрет удаления единственного курса
            return false
        }

        val rows = db.delete("user_courses", "id = ? AND user_login = ?", arrayOf(ucId.toString(), login))
        if (rows > 0) {
            if (getActiveUcId(login) == ucId) {
                val remaining = getEnrolled(login)
                val nextActive = remaining.firstOrNull()?.id ?: -1
                setActiveUcId(login, nextActive)
            }
            return true
        }
        return false
    }

    // ── Gems / Streak ──

    fun getGems(login: String): Int {
        val cursor = db.query(
            "user_stats",
            arrayOf("gems"),
            "user_login = ?",
            arrayOf(login),
            null, null, null
        )
        var gems = 0
        if (cursor.moveToFirst()) {
            gems = cursor.getInt(0)
        }
        cursor.close()
        return gems
    }

    fun addGems(login: String, amount: Int) {
        val curGems = getGems(login)
        val newGems = curGems + amount
        val values = ContentValues().apply {
            put("user_login", login)
            put("gems", newGems)
        }
        val rows = db.update("user_stats", values, "user_login = ?", arrayOf(login))
        if (rows == 0) {
            values.put("active_course_id", -1)
            values.put("streak", 0)
            db.insert("user_stats", null, values)
        }
    }

    fun getStreak(login: String): Int {
        val cursor = db.query(
            "user_stats",
            arrayOf("streak"),
            "user_login = ?",
            arrayOf(login),
            null, null, null
        )
        var streak = 0
        if (cursor.moveToFirst()) {
            streak = cursor.getInt(0)
        }
        cursor.close()
        return streak
    }

    fun incrementStreak(login: String) {
        val curStreak = getStreak(login)
        val newStreak = curStreak + 1
        val values = ContentValues().apply {
            put("user_login", login)
            put("streak", newStreak)
        }
        val rows = db.update("user_stats", values, "user_login = ?", arrayOf(login))
        if (rows == 0) {
            values.put("active_course_id", -1)
            values.put("gems", 0)
            db.insert("user_stats", null, values)
        }
    }
}
