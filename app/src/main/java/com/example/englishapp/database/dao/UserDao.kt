package com.example.englishapp.database.dao

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import com.example.englishapp.database.model.UserEntity

class UserDao(private val dbProvider: () -> SQLiteDatabase) {

    private val db get() = dbProvider()

    fun userExists(login: String): Boolean {
        val cursor = db.query(
            "users",
            arrayOf("id"),
            "login = ?",
            arrayOf(login),
            null, null, null
        )
        val exists = cursor.moveToFirst()
        cursor.close()
        return exists
    }

    fun checkPassword(login: String, password: String): Boolean {
        val cursor = db.query(
            "users",
            arrayOf("password"),
            "login = ?",
            arrayOf(login),
            null, null, null
        )
        var match = false
        if (cursor.moveToFirst()) {
            match = (cursor.getString(0) == password)
        }
        cursor.close()
        return match
    }

    fun registerUser(login: String, password: String): Boolean {
        val values = ContentValues().apply {
            put("login", login)
            put("password", password)
            put("nick", login)
            put("avatar_path", "")
            put("created_at", System.currentTimeMillis())
        }
        val id = db.insertWithOnConflict("users", null, values, SQLiteDatabase.CONFLICT_IGNORE)
        return id != -1L
    }

    fun getAllUsers(): List<String> {
        val result = mutableListOf<String>()
        val cursor = db.query(
            "users",
            arrayOf("login"),
            "login != ?",
            arrayOf("admin"),
            null, null, "login ASC"
        )
        while (cursor.moveToNext()) {
            result.add(cursor.getString(0))
        }
        cursor.close()
        return result
    }

    fun getNick(login: String): String {
        val cursor = db.query(
            "users",
            arrayOf("nick"),
            "login = ?",
            arrayOf(login),
            null, null, null
        )
        var nick = login
        if (cursor.moveToFirst()) {
            val dbNick = cursor.getString(0)
            if (!dbNick.isNullOrEmpty()) {
                nick = dbNick
            }
        }
        cursor.close()
        return nick
    }

    fun setNick(login: String, nick: String) {
        val values = ContentValues().apply {
            put("nick", nick)
        }
        db.update("users", values, "login = ?", arrayOf(login))
    }

    fun getAvatarPath(login: String): String {
        val cursor = db.query(
            "users",
            arrayOf("avatar_path"),
            "login = ?",
            arrayOf(login),
            null, null, null
        )
        var path = ""
        if (cursor.moveToFirst()) {
            path = cursor.getString(0) ?: ""
        }
        cursor.close()
        return path
    }

    fun setAvatarPath(login: String, path: String) {
        val values = ContentValues().apply {
            put("avatar_path", path)
        }
        db.update("users", values, "login = ?", arrayOf(login))
    }

    fun getUser(login: String): UserEntity? {
        val cursor = db.query(
            "users",
            arrayOf("id", "login", "password", "nick", "avatar_path", "created_at"),
            "login = ?",
            arrayOf(login),
            null, null, null
        )
        var user: UserEntity? = null
        if (cursor.moveToFirst()) {
            user = UserEntity(
                id = cursor.getLong(0),
                login = cursor.getString(1),
                password = cursor.getString(2),
                nick = cursor.getString(3),
                avatarPath = cursor.getString(4) ?: "",
                createdAt = cursor.getLong(5)
            )
        }
        cursor.close()
        return user
    }
}
