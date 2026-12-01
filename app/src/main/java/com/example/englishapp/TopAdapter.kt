package com.example.englishapp

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView

// Модель игрока в таблице лидеров
data class Player(
    val login: String,
    val nick: String,
    val xp: Int,
    val isMe: Boolean,
    val avatarPath: String,
    val streak: Int = 1,
    val languages: List<String> = listOf("🇬🇧 English"),
    val bio: String = "Учу языки в Cap On Cat! 🚀"
)

// Адаптер строк таблицы лидеров
class TopAdapter(
    private val context: Context,
    private val players: List<Player>
) : BaseAdapter() {

    private val me = Storage.getCurrent(context)

    override fun getCount(): Int = players.size

    override fun getItem(position: Int): Any = players[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView
            ?: LayoutInflater.from(context).inflate(R.layout.item_top, parent, false)
        val player = players[position]

        val tvPlace = view.findViewById<TextView>(R.id.tvPlace)
        val ivAvatar = view.findViewById<ImageView>(R.id.ivTopAvatar)
        val tvNick = view.findViewById<TextView>(R.id.tvTopNick)
        val tvFriendBadge = view.findViewById<TextView>(R.id.tvFriendBadge)
        val tvTopLangs = view.findViewById<TextView>(R.id.tvTopLangs)
        val tvXp = view.findViewById<TextView>(R.id.tvTopXp)

        // Медали для топ-3
        tvPlace.text = when (position) {
            0 -> "🥇"
            1 -> "🥈"
            2 -> "🥉"
            else -> (position + 1).toString()
        }

        Avatar.show(ivAvatar, player.avatarPath)

        if (player.isMe) {
            tvNick.text = player.nick + " " + Strings.t(context, "you")
        } else {
            tvNick.text = player.nick
        }

        // Значок дружбы
        val isFriend = !player.isMe && FriendStore.isFriend(context, me, player.login)
        tvFriendBadge.visibility = if (isFriend) View.VISIBLE else View.GONE

        // Изучаемые языки (флаги и названия)
        tvTopLangs.text = player.languages.joinToString(" • ")

        tvXp.text = "${player.xp} XP"

        return view
    }
}
