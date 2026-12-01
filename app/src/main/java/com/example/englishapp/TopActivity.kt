package com.example.englishapp

import android.content.Intent
import android.os.Bundle
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class TopActivity : AppCompatActivity() {

    private lateinit var listTop: ListView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_top)

        Nav.setup(this)

        val tvTopTitle = findViewById<TextView>(R.id.tvTopTitle)
        tvTopTitle.text = Strings.t(this, "top_title")
        listTop = findViewById(R.id.listTop)
    }

    override fun onResume() {
        super.onResume()

        val me = Storage.getCurrent(this)
        val players = ArrayList<Player>()

        // 1. Все локальные зарегистрированные пользователи из базы данных
        val appLang = Storage.getLang(this)

        for (login in Storage.getAllUsers(this)) {
            val enrolled = CourseStore.getEnrolled(this, login)
            val langs = if (enrolled.isNotEmpty()) {
                enrolled.mapNotNull { uc ->
                    CourseCatalog.find(uc.courseId)?.let { "${it.flag} ${it.targetName}" }
                }
            } else {
                listOf("🇬🇧 English")
            }

            players.add(
                Player(
                    login = login,
                    nick = Storage.getNick(this, login),
                    xp = Storage.getTotalXp(this, login),
                    isMe = (login == me),
                    avatarPath = Storage.getAvatarPath(this, login),
                    streak = CourseStore.getStreak(this, login).coerceAtLeast(1),
                    languages = langs,
                    bio = if (login == me) Strings.t(this, "my_profile_bio") else Strings.t(this, "default_bio")
                )
            )
        }

        // 2. Демо-игроки с подробными профилями
        players.add(
            Player(
                login = "anna",
                nick = "Anna",
                xp = 240,
                isMe = false,
                avatarPath = "",
                streak = 7,
                languages = listOf("🇬🇧 English", "🇪🇸 Español"),
                bio = if (appLang == "en") "Learning English for travel and career! ✈️" else "Учу английский для путешествий и работы! ✈️"
            )
        )
        players.add(
            Player(
                login = "max",
                nick = "Max",
                xp = 180,
                isMe = false,
                avatarPath = "",
                streak = 5,
                languages = listOf("🇩🇪 Deutsch", "🇬🇧 English"),
                bio = if (appLang == "en") "Guten Tag! Passionate about German culture & language 🇩🇪" else "Guten Tag! Люблю немецкую культуру и язык 🇩🇪"
            )
        )
        players.add(
            Player(
                login = "olga",
                nick = "Olga",
                xp = 130,
                isMe = false,
                avatarPath = "",
                streak = 3,
                languages = listOf("🇬🇧 English"),
                bio = if (appLang == "en") "Practicing 15 minutes every day on Cap On Cat 📚" else "Каждый день по 15 минут в Cap On Cat 📚"
            )
        )
        players.add(
            Player(
                login = "david",
                nick = "David",
                xp = 95,
                isMe = false,
                avatarPath = "",
                streak = 2,
                languages = listOf("🇯🇵 Japanese"),
                bio = if (appLang == "en") "Mastering Japanese kanji and basic conversation 🇯🇵" else "Учу кандзи и базовые фразы на японском 🇯🇵"
            )
        )
        players.add(
            Player(
                login = "elena",
                nick = "Elena",
                xp = 70,
                isMe = false,
                avatarPath = "",
                streak = 1,
                languages = listOf("🇪🇸 Español"),
                bio = if (appLang == "en") "¡Hola! Aspiring polyglot 🌟" else "¡Hola! Начинающий полиглот 🌟"
            )
        )

        // Сортировка по убыванию опыта XP, берём топ-10
        val top = players.sortedByDescending { it.xp }.take(10)
        listTop.adapter = TopAdapter(this, top)

        // Нажатие на человека в топе — переход в его профиль!
        listTop.setOnItemClickListener { _, _, position, _ ->
            SoundManager.playClick(this)
            val player = top[position]
            val intent = Intent(this, UserProfileActivity::class.java).apply {
                putExtra("user_login", player.login)
                putExtra("user_nick", player.nick)
                putExtra("user_xp", player.xp)
                putExtra("user_avatar", player.avatarPath)
                putExtra("user_streak", player.streak)
                putExtra("user_bio", player.bio)
                putStringArrayListExtra("user_langs", ArrayList(player.languages))
            }
            startActivity(intent)
        }
    }
}
