package com.example.englishapp

import android.content.Context
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatDelegate
import com.example.englishapp.database.AppDatabase

/**
 * Storage — единая точка доступа к данным приложения.
 * Все персистентные данные (пользователи, прогресс, словарь, истории)
 * хранятся в реляционной базе данных SQLite (AppDatabase).
 * Сессия и кэш настроек синхронизируются через SharedPreferences.
 */
object Storage {

    const val ADMIN_LOGIN = "admin"
    const val ADMIN_PASSWORD = "admin123"
    val LANGUAGES = listOf("English", "Español", "Deutsch")

    private fun db(context: Context): AppDatabase {
        return AppDatabase.getInstance(context)
    }

    private fun prefs(context: Context): SharedPreferences {
        return context.getSharedPreferences("linguaseed", Context.MODE_PRIVATE)
    }

    // ---------- Пользователи ----------

    fun userExists(context: Context, login: String): Boolean {
        if (login == ADMIN_LOGIN) return true
        return db(context).userDao.userExists(login)
    }

    fun checkPassword(context: Context, login: String, password: String): Boolean {
        if (login == ADMIN_LOGIN) return password == ADMIN_PASSWORD
        return db(context).userDao.checkPassword(login, password)
    }

    fun registerUser(context: Context, login: String, password: String) {
        db(context).userDao.registerUser(login, password)
    }

    fun getAllUsers(context: Context): List<String> {
        return db(context).userDao.getAllUsers()
    }

    fun getCurrent(context: Context): String {
        return prefs(context).getString("current", "") ?: ""
    }

    fun setCurrent(context: Context, login: String) {
        prefs(context).edit().putString("current", login).apply()
    }

    fun logout(context: Context) {
        prefs(context).edit().remove("current").apply()
    }

    // ---------- Ник и аватарка ----------

    fun getNick(context: Context, login: String): String {
        if (login == ADMIN_LOGIN) return "Admin"
        return db(context).userDao.getNick(login)
    }

    fun setNick(context: Context, login: String, nick: String) {
        db(context).userDao.setNick(login, nick)
    }

    fun getAvatarPath(context: Context, login: String): String {
        return db(context).userDao.getAvatarPath(login)
    }

    fun setAvatarPath(context: Context, login: String, path: String) {
        db(context).userDao.setAvatarPath(login, path)
    }

    // ---------- XP и лучший результат ----------

    fun getXp(context: Context, login: String, language: String): Int {
        return db(context).progressDao.getXp(login, language)
    }

    fun addXp(context: Context, login: String, language: String, amount: Int) {
        db(context).progressDao.addXp(login, language, amount)
    }

    fun getTotalXp(context: Context, login: String): Int {
        return db(context).progressDao.getTotalXp(login)
    }

    fun getBest(context: Context, login: String, language: String): Int {
        return db(context).progressDao.getBest(login, language)
    }

    fun saveBest(context: Context, login: String, language: String, percent: Int) {
        db(context).progressDao.saveBest(login, language, percent)
    }

    fun resetProgress(context: Context, login: String) {
        db(context).progressDao.resetProgress(login)
    }

    // ---------- Словарь пользователя ----------

    fun getWords(context: Context, login: String): List<Pair<String, String>> {
        return db(context).wordDao.getWords(login)
    }

    fun addWord(context: Context, login: String, word: String, translation: String) {
        db(context).wordDao.addWord(login, word, translation)
    }

    fun removeWord(context: Context, login: String, index: Int) {
        db(context).wordDao.removeWordByIndex(login, index)
    }

    // ---------- Истории (общие для всех) ----------

    fun getStories(context: Context): List<Story> {
        return db(context).storyDao.getStories()
    }

    fun getStories(context: Context, language: String): List<Story> {
        return db(context).storyDao.getStories(language)
    }

    fun addStory(context: Context, story: Story) {
        db(context).storyDao.addStory(story)
    }

    // ---------- Настройки ----------

    fun getLang(context: Context): String {
        val cached = prefs(context).getString("app_lang", null)
        if (cached != null) return cached
        val dbVal = db(context).settingsDao.get("app_lang", "ru")
        prefs(context).edit().putString("app_lang", dbVal).apply()
        return dbVal
    }

    fun setLang(context: Context, lang: String) {
        prefs(context).edit().putString("app_lang", lang).apply()
        db(context).settingsDao.set("app_lang", lang)
    }

    fun getLessonSize(context: Context): Int {
        if (prefs(context).contains("lesson_size")) {
            return prefs(context).getInt("lesson_size", 5)
        }
        val dbVal = db(context).settingsDao.getInt("lesson_size", 5)
        prefs(context).edit().putInt("lesson_size", dbVal).apply()
        return dbVal
    }

    fun setLessonSize(context: Context, size: Int) {
        prefs(context).edit().putInt("lesson_size", size).apply()
        db(context).settingsDao.setInt("lesson_size", size)
    }

    fun getTheme(context: Context): String {
        val cached = prefs(context).getString("theme", null)
        if (cached != null) return cached
        val dbVal = db(context).settingsDao.get("theme", "auto")
        prefs(context).edit().putString("theme", dbVal).apply()
        return dbVal
    }

    fun setTheme(context: Context, theme: String) {
        prefs(context).edit().putString("theme", theme).apply()
        db(context).settingsDao.set("theme", theme)
    }

    fun isSoundEnabled(context: Context): Boolean {
        if (prefs(context).contains("sound_effects")) {
            return prefs(context).getBoolean("sound_effects", true)
        }
        val dbVal = db(context).settingsDao.get("sound_effects", "true") == "true"
        prefs(context).edit().putBoolean("sound_effects", dbVal).apply()
        return dbVal
    }

    fun setSoundEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean("sound_effects", enabled).apply()
        db(context).settingsDao.set("sound_effects", if (enabled) "true" else "false")
    }

    fun applyTheme(context: Context) {
        val mode = when (getTheme(context)) {
            "light" -> AppCompatDelegate.MODE_NIGHT_NO
            "dark" -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        AppCompatDelegate.setDefaultNightMode(mode)
    }
}
