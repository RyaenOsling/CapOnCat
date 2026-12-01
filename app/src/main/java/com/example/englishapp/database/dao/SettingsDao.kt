package com.example.englishapp.database.dao

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase

class SettingsDao(private val dbProvider: () -> SQLiteDatabase) {

    private val db get() = dbProvider()

    fun get(key: String, defaultValue: String): String {
        val cursor = db.query(
            "app_settings",
            arrayOf("value"),
            "key = ?",
            arrayOf(key),
            null, null, null
        )
        var result = defaultValue
        if (cursor.moveToFirst()) {
            val v = cursor.getString(0)
            if (v != null) {
                result = v
            }
        }
        cursor.close()
        return result
    }

    fun set(key: String, value: String) {
        val values = ContentValues().apply {
            put("key", key)
            put("value", value)
        }
        db.insertWithOnConflict("app_settings", null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun getInt(key: String, defaultValue: Int): Int {
        val str = get(key, defaultValue.toString())
        return str.toIntOrNull() ?: defaultValue
    }

    fun setInt(key: String, value: Int) {
        set(key, value.toString())
    }

    fun remove(key: String) {
        db.delete("app_settings", "key = ?", arrayOf(key))
    }
}
