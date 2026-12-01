package com.example.englishapp.database.dao

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import com.example.englishapp.database.model.WordEntity

class WordDao(private val dbProvider: () -> SQLiteDatabase) {

    private val db get() = dbProvider()

    private val defaultInitialWords = listOf(
        Pair("hello", "привет"),
        Pair("thanks", "спасибо"),
        Pair("house", "дом")
    )

    fun getWords(login: String): List<Pair<String, String>> {
        ensureInitialWordsSeeded(login)
        val list = mutableListOf<Pair<String, String>>()
        val cursor = db.query(
            "words",
            arrayOf("word", "translation"),
            "user_login = ?",
            arrayOf(login),
            null, null, "id ASC"
        )
        while (cursor.moveToNext()) {
            list.add(Pair(cursor.getString(0), cursor.getString(1)))
        }
        cursor.close()
        return list
    }

    fun getWordEntities(login: String): List<WordEntity> {
        ensureInitialWordsSeeded(login)
        val list = mutableListOf<WordEntity>()
        val cursor = db.query(
            "words",
            arrayOf("id", "user_login", "word", "translation", "created_at"),
            "user_login = ?",
            arrayOf(login),
            null, null, "id ASC"
        )
        while (cursor.moveToNext()) {
            list.add(
                WordEntity(
                    id = cursor.getLong(0),
                    userLogin = cursor.getString(1),
                    word = cursor.getString(2),
                    translation = cursor.getString(3),
                    createdAt = cursor.getLong(4)
                )
            )
        }
        cursor.close()
        return list
    }

    fun addWord(login: String, word: String, translation: String): Long {
        val cleanWord = word.trim()
        val cleanTrans = translation.trim()
        if (cleanWord.isEmpty() || cleanTrans.isEmpty()) return -1L

        val values = ContentValues().apply {
            put("user_login", login)
            put("word", cleanWord)
            put("translation", cleanTrans)
            put("created_at", System.currentTimeMillis())
        }
        return db.insert("words", null, values)
    }

    fun removeWordByIndex(login: String, index: Int): Boolean {
        val cursor = db.query(
            "words",
            arrayOf("id"),
            "user_login = ?",
            arrayOf(login),
            null, null, "id ASC"
        )
        var targetId: Long? = null
        var currentIndex = 0
        while (cursor.moveToNext()) {
            if (currentIndex == index) {
                targetId = cursor.getLong(0)
                break
            }
            currentIndex++
        }
        cursor.close()

        return if (targetId != null) {
            db.delete("words", "id = ?", arrayOf(targetId.toString())) > 0
        } else {
            false
        }
    }

    fun removeWordById(id: Long): Boolean {
        return db.delete("words", "id = ?", arrayOf(id.toString())) > 0
    }

    private fun ensureInitialWordsSeeded(login: String) {
        if (login.isEmpty()) return
        // Проверяем, есть ли запись в таблице user_stats (флаг инициализации слов) или слова
        val countCursor = db.rawQuery(
            "SELECT COUNT(*) FROM words WHERE user_login = ?",
            arrayOf(login)
        )
        var count = 0
        if (countCursor.moveToFirst()) {
            count = countCursor.getInt(0)
        }
        countCursor.close()

        // Проверяем, не инициализировался ли уже пользователь
        val initCursor = db.query(
            "app_settings",
            arrayOf("value"),
            "key = ?",
            arrayOf("words_seeded_$login"),
            null, null, null
        )
        val alreadySeeded = initCursor.moveToFirst()
        initCursor.close()

        if (count == 0 && !alreadySeeded) {
            for (p in defaultInitialWords) {
                val cv = ContentValues().apply {
                    put("user_login", login)
                    put("word", p.first)
                    put("translation", p.second)
                    put("created_at", System.currentTimeMillis())
                }
                db.insert("words", null, cv)
            }
            val settingCv = ContentValues().apply {
                put("key", "words_seeded_$login")
                put("value", "true")
            }
            db.insertWithOnConflict("app_settings", null, settingCv, SQLiteDatabase.CONFLICT_REPLACE)
        }
    }
}
