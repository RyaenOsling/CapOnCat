package com.example.englishapp

import android.content.Context
import com.example.englishapp.database.AppDatabase

object FriendStore {

    private fun db(context: Context) = AppDatabase.getInstance(context)

    fun getFriends(context: Context, me: String): Set<String> {
        if (me.isEmpty()) return emptySet()
        val raw = db(context).settingsDao.get("friends_$me", "")
        if (raw.isEmpty()) return emptySet()
        return raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
    }

    fun isFriend(context: Context, me: String, targetLogin: String): Boolean {
        if (me.isEmpty() || targetLogin.isEmpty()) return false
        return getFriends(context, me).contains(targetLogin)
    }

    fun toggleFriend(context: Context, me: String, targetLogin: String): Boolean {
        if (me.isEmpty() || targetLogin.isEmpty() || me == targetLogin) return false
        val current = getFriends(context, me).toMutableSet()
        val willBeFriend = !current.contains(targetLogin)
        if (willBeFriend) {
            current.add(targetLogin)
        } else {
            current.remove(targetLogin)
        }
        db(context).settingsDao.set("friends_$me", current.joinToString(","))
        return willBeFriend
    }

    fun getFriendsCount(context: Context, login: String): Int {
        return getFriends(context, login).size
    }
}
