package com.example.englishapp.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(
    context,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {

    companion object {
        const val DATABASE_NAME = "linguaseed.db"
        const val DATABASE_VERSION = 1

        const val TABLE_USERS = "users"
        const val TABLE_USER_PROGRESS = "user_progress"
        const val TABLE_WORDS = "words"
        const val TABLE_STORIES = "stories"
        const val TABLE_USER_COURSES = "user_courses"
        const val TABLE_USER_STATS = "user_stats"
        const val TABLE_APP_SETTINGS = "app_settings"
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        // 1. Таблица пользователей
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_USERS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                login TEXT UNIQUE NOT NULL,
                password TEXT NOT NULL,
                nick TEXT NOT NULL,
                avatar_path TEXT DEFAULT '',
                created_at INTEGER DEFAULT (strftime('%s', 'now'))
            )
            """.trimIndent()
        )

        // 2. Таблица прогресса по языкам
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_USER_PROGRESS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_login TEXT NOT NULL,
                language TEXT NOT NULL,
                xp INTEGER DEFAULT 0,
                best_score INTEGER DEFAULT -1,
                UNIQUE(user_login, language)
            )
            """.trimIndent()
        )

        // 3. Таблица личного словаря
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_WORDS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_login TEXT NOT NULL,
                word TEXT NOT NULL,
                translation TEXT NOT NULL,
                created_at INTEGER DEFAULT (strftime('%s', 'now'))
            )
            """.trimIndent()
        )

        // 4. Таблица историй
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_STORIES (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                language TEXT NOT NULL,
                text TEXT NOT NULL
            )
            """.trimIndent()
        )

        // 5. Таблица курсов пользователя
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_USER_COURSES (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_login TEXT NOT NULL,
                course_id TEXT NOT NULL,
                xp INTEGER DEFAULT 0,
                current_lesson_id INTEGER DEFAULT 1,
                UNIQUE(user_login, course_id)
            )
            """.trimIndent()
        )

        // 6. Таблица статистики пользователя (gems, streak, active_course_id)
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_USER_STATS (
                user_login TEXT PRIMARY KEY NOT NULL,
                active_course_id INTEGER DEFAULT -1,
                gems INTEGER DEFAULT 0,
                streak INTEGER DEFAULT 0
            )
            """.trimIndent()
        )

        // 7. Таблица общих настроек
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_APP_SETTINGS (
                key TEXT PRIMARY KEY NOT NULL,
                value TEXT NOT NULL
            )
            """.trimIndent()
        )

        seedInitialData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Миграции при изменении схемы
    }

    private fun seedInitialData(db: SQLiteDatabase) {
        // Администратор по умолчанию
        val admin = ContentValues().apply {
            put("login", "admin")
            put("password", "admin123")
            put("nick", "Admin")
            put("avatar_path", "")
            put("created_at", System.currentTimeMillis())
        }
        db.insertWithOnConflict(TABLE_USERS, null, admin, SQLiteDatabase.CONFLICT_IGNORE)

        // Предустановленные истории
        val defaultStories = listOf(
            Triple("My day", "English",
                "Hello! My name is Tom. I get up at seven o'clock. I drink tea and eat bread. Then I go to school. I like my school."),
            Triple("The cat", "English",
                "I have a cat. Her name is Mia. Mia is small and white. She likes milk and sleeps on the sofa. Mia is my best friend."),
            Triple("Mi familia", "Español",
                "Hola. Me llamo Ana. Tengo una familia pequeña. Mi madre se llama Rosa y mi padre se llama Luis. Vivimos en una casa grande."),
            Triple("En el mercado", "Español",
                "Hoy voy al mercado. Compro pan, leche y manzanas. La fruta es muy fresca. Me gusta el mercado."),
            Triple("Meine Stadt", "Deutsch",
                "Ich wohne in einer kleinen Stadt. Die Stadt hat einen Park und eine Schule. Am Wochenende gehe ich mit meinem Hund spazieren."),
            Triple("Das Frühstück", "Deutsch",
                "Am Morgen esse ich Brot mit Käse. Ich trinke Milch. Mein Bruder trinkt Kaffee. Das Frühstück ist lecker.")
        )

        for (s in defaultStories) {
            val cv = ContentValues().apply {
                put("title", s.first)
                put("language", s.second)
                put("text", s.third)
            }
            db.insert(TABLE_STORIES, null, cv)
        }
    }
}
