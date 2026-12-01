package com.example.englishapp.database

import android.content.Context
import android.content.SharedPreferences
import android.database.sqlite.SQLiteDatabase
import com.example.englishapp.Story
import com.example.englishapp.database.dao.ProgressDao
import com.example.englishapp.database.dao.SettingsDao
import com.example.englishapp.database.dao.StoryDao
import com.example.englishapp.database.dao.UserCourseDao
import com.example.englishapp.database.dao.UserDao
import com.example.englishapp.database.dao.WordDao

/**
 * Главный класс базы данных приложения (Singleton).
 * Предоставляет доступ ко всем DAO и управляет подключением к SQLite.
 */
class AppDatabase private constructor(context: Context) {

    private val dbHelper = DatabaseHelper(context.applicationContext)

    val writableDatabase: SQLiteDatabase
        get() = dbHelper.writableDatabase

    val readableDatabase: SQLiteDatabase
        get() = dbHelper.readableDatabase

    val userDao = UserDao { writableDatabase }
    val progressDao = ProgressDao { writableDatabase }
    val wordDao = WordDao { writableDatabase }
    val storyDao = StoryDao { writableDatabase }
    val userCourseDao = UserCourseDao { writableDatabase }
    val settingsDao = SettingsDao { writableDatabase }

    init {
        // Миграция старых данных из SharedPreferences (если они были)
        migrateFromSharedPreferences(context.applicationContext)
    }

    private fun migrateFromSharedPreferences(context: Context) {
        val prefs = context.getSharedPreferences("linguaseed", Context.MODE_PRIVATE)
        if (prefs.getBoolean("db_migrated", false)) {
            return
        }

        try {
            // 1. Миграция пользователей
            for (key in prefs.all.keys) {
                if (key.startsWith("pass_")) {
                    val login = key.substring(5)
                    val pass = prefs.getString(key, "") ?: ""
                    if (login.isNotEmpty() && pass.isNotEmpty()) {
                        userDao.registerUser(login, pass)
                        val nick = prefs.getString("nick_$login", login) ?: login
                        userDao.setNick(login, nick)
                        val avatar = prefs.getString("avatar_$login", "") ?: ""
                        if (avatar.isNotEmpty()) {
                            userDao.setAvatarPath(login, avatar)
                        }
                    }
                }
            }

            // 2. Миграция XP и best score
            val languages = listOf("English", "Español", "Deutsch")
            val allUsers = userDao.getAllUsers()
            for (login in allUsers) {
                for (lang in languages) {
                    val xp = prefs.getInt("xp_${login}_$lang", 0)
                    if (xp > 0) {
                        progressDao.addXp(login, lang, xp)
                    }
                    val best = prefs.getInt("best_${login}_$lang", -1)
                    if (best >= 0) {
                        progressDao.saveBest(login, lang, best)
                    }
                }
            }

            // 3. Миграция слов словаря
            for (login in allUsers) {
                val rawWords = prefs.getString("words_$login", null)
                if (!rawWords.isNullOrEmpty()) {
                    for (item in rawWords.split("<#>")) {
                        val parts = item.split("<;>")
                        if (parts.size == 2) {
                            wordDao.addWord(login, parts[0], parts[1])
                        }
                    }
                }
            }

            // 4. Миграция историй
            val rawStories = prefs.getString("stories", null)
            if (!rawStories.isNullOrEmpty()) {
                for (item in rawStories.split("<#>")) {
                    val parts = item.split("<;>")
                    if (parts.size == 3) {
                        storyDao.addStory(Story(parts[0], parts[1], parts[2]))
                    }
                }
            }

            // 5. Миграция курсов (CourseStore)
            for (login in allUsers) {
                val rawIds = prefs.getString("uc_ids_$login", "") ?: ""
                if (rawIds.isNotEmpty()) {
                    for (idStr in rawIds.split(",")) {
                        val id = idStr.toIntOrNull() ?: continue
                        val courseId = prefs.getString("uc_${id}_course", "") ?: ""
                        if (courseId.isNotEmpty()) {
                            val xp = prefs.getInt("uc_${id}_xp", 0)
                            val lesson = prefs.getInt("uc_${id}_lesson", 1)
                            val uc = userCourseDao.enroll(login, courseId)
                            if (xp > 0) userCourseDao.addCourseXp(uc.id, xp)
                            if (lesson > 1) userCourseDao.setLesson(uc.id, lesson)
                        }
                    }
                }
                val activeUc = prefs.getInt("active_uc_$login", -1)
                if (activeUc > 0) {
                    userCourseDao.setActiveUcId(login, activeUc)
                }
                val gems = prefs.getInt("gems_$login", 0)
                if (gems > 0) userCourseDao.addGems(login, gems)
                val streak = prefs.getInt("global_streak_$login", 0)
                if (streak > 0) {
                    for (s in 1..streak) userCourseDao.incrementStreak(login)
                }
            }

            // 6. Миграция настроек
            val appLang = prefs.getString("app_lang", null)
            if (appLang != null) settingsDao.set("app_lang", appLang)

            val lessonSize = prefs.getInt("lesson_size", -1)
            if (lessonSize > 0) settingsDao.setInt("lesson_size", lessonSize)

            val theme = prefs.getString("theme", null)
            if (theme != null) settingsDao.set("theme", theme)

            prefs.edit().putBoolean("db_migrated", true).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: AppDatabase(context).also { INSTANCE = it }
            }
        }
    }
}
