package com.example.englishapp.database.dao

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase

class ProgressDao(private val dbProvider: () -> SQLiteDatabase) {

    private val db get() = dbProvider()

    fun getXp(login: String, language: String): Int {
        val cursor = db.query(
            "user_progress",
            arrayOf("xp"),
            "user_login = ? AND language = ?",
            arrayOf(login, language),
            null, null, null
        )
        var xp = 0
        if (cursor.moveToFirst()) {
            xp = cursor.getInt(0)
        }
        cursor.close()
        return xp
    }

    fun addXp(login: String, language: String, amount: Int) {
        val currentXp = getXp(login, language)
        val newXp = currentXp + amount

        val values = ContentValues().apply {
            put("user_login", login)
            put("language", language)
            put("xp", newXp)
        }
        val rows = db.update(
            "user_progress",
            values,
            "user_login = ? AND language = ?",
            arrayOf(login, language)
        )
        if (rows == 0) {
            values.put("best_score", -1)
            db.insert("user_progress", null, values)
        }
    }

    fun getTotalXp(login: String): Int {
        val cursor = db.rawQuery(
            "SELECT COALESCE(SUM(xp), 0) FROM user_progress WHERE user_login = ?",
            arrayOf(login)
        )
        var total = 0
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0)
        }
        cursor.close()
        return total
    }

    fun getBest(login: String, language: String): Int {
        val cursor = db.query(
            "user_progress",
            arrayOf("best_score"),
            "user_login = ? AND language = ?",
            arrayOf(login, language),
            null, null, null
        )
        var best = -1
        if (cursor.moveToFirst()) {
            best = cursor.getInt(0)
        }
        cursor.close()
        return best
    }

    fun saveBest(login: String, language: String, percent: Int) {
        val currentBest = getBest(login, language)
        if (percent > currentBest) {
            val values = ContentValues().apply {
                put("user_login", login)
                put("language", language)
                put("best_score", percent)
            }
            val rows = db.update(
                "user_progress",
                values,
                "user_login = ? AND language = ?",
                arrayOf(login, language)
            )
            if (rows == 0) {
                values.put("xp", 0)
                db.insert("user_progress", null, values)
            }
        }
    }

    fun resetProgress(login: String) {
        val values = ContentValues().apply {
            put("xp", 0)
            put("best_score", -1)
        }
        db.update(
            "user_progress",
            values,
            "user_login = ?",
            arrayOf(login)
        )
    }
}
