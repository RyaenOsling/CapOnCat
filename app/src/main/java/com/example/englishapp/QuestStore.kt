package com.example.englishapp

import android.content.Context
import com.example.englishapp.database.AppDatabase

data class Quest(
    val id: String,
    val title: String,
    val current: Int,
    val target: Int,
    val rewardGems: Int,
    val isClaimed: Boolean
) {
    val isCompleted: Boolean get() = current >= target
    val progressPercent: Int get() = if (target > 0) ((current.toFloat() / target) * 100).toInt().coerceIn(0, 100) else 0
}

object QuestStore {

    private fun db(context: Context) = AppDatabase.getInstance(context)

    fun getQuests(context: Context, login: String): List<Quest> {
        val s = db(context).settingsDao
        val lessons = s.getInt("quest_lessons_$login", 0)
        val xp = s.getInt("quest_xp_$login", 0)
        val audio = s.getInt("quest_audio_$login", 0)
        val words = s.getInt("quest_words_$login", 0)

        val c1 = s.get("quest_claimed_${login}_1", "false") == "true"
        val c2 = s.get("quest_claimed_${login}_2", "false") == "true"
        val c3 = s.get("quest_claimed_${login}_3", "false") == "true"
        val c4 = s.get("quest_claimed_${login}_4", "false") == "true"

        return listOf(
            Quest("1", Strings.t(context, "quest_lesson_title"), lessons, 1, 15, c1),
            Quest("2", Strings.t(context, "quest_xp_title"), xp, 30, 20, c2),
            Quest("3", Strings.t(context, "quest_audio_title"), audio, 1, 10, c3),
            Quest("4", Strings.t(context, "quest_words_title"), words, 5, 15, c4)
        )
    }

    fun hasUnclaimedQuests(context: Context, login: String): Boolean {
        return getQuests(context, login).any { it.isCompleted && !it.isClaimed }
    }

    fun recordLessonCompleted(context: Context, login: String, earnedXp: Int, wasAudio: Boolean) {
        val s = db(context).settingsDao
        val curLessons = s.getInt("quest_lessons_$login", 0)
        s.setInt("quest_lessons_$login", curLessons + 1)

        val curXp = s.getInt("quest_xp_$login", 0)
        s.setInt("quest_xp_$login", curXp + earnedXp)

        if (wasAudio) {
            val curAudio = s.getInt("quest_audio_$login", 0)
            s.setInt("quest_audio_$login", curAudio + 1)
        }
    }

    fun recordWordReviewed(context: Context, login: String) {
        val s = db(context).settingsDao
        val curWords = s.getInt("quest_words_$login", 0)
        s.setInt("quest_words_$login", curWords + 1)
    }

    fun claimQuest(context: Context, login: String, questId: String): Boolean {
        val quests = getQuests(context, login)
        val q = quests.firstOrNull { it.id == questId } ?: return false
        if (!q.isCompleted || q.isClaimed) return false

        val s = db(context).settingsDao
        s.set("quest_claimed_${login}_$questId", "true")
        CourseStore.addGems(context, login, q.rewardGems)
        return true
    }

    fun isChestOpened(context: Context, login: String, chestId: Int): Boolean {
        return db(context).settingsDao.get("chest_${login}_$chestId", "false") == "true"
    }

    fun openChest(context: Context, login: String, chestId: Int, rewardGems: Int): Boolean {
        if (isChestOpened(context, login, chestId)) return false
        db(context).settingsDao.set("chest_${login}_$chestId", "true")
        CourseStore.addGems(context, login, rewardGems)
        return true
    }
}
