package com.example.englishapp

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class UserProfileActivity : AppCompatActivity() {

    private lateinit var myLogin: String
    private lateinit var targetLogin: String
    private lateinit var targetNick: String
    private var targetXp: Int = 0
    private var targetAvatar: String = ""
    private var targetStreak: Int = 1
    private var targetBio: String = ""
    private var targetLangs: ArrayList<String> = arrayListOf()

    private lateinit var btnToggleFriend: Button
    private lateinit var tvFriendsStat: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_profile)

        val appLang = Storage.getLang(this)
        myLogin = Storage.getCurrent(this)

        targetLogin = intent.getStringExtra("user_login") ?: ""
        targetNick = intent.getStringExtra("user_nick") ?: targetLogin
        targetXp = intent.getIntExtra("user_xp", 0)
        targetAvatar = intent.getStringExtra("user_avatar") ?: ""
        targetStreak = intent.getIntExtra("user_streak", 1)
        val defaultBio = Strings.t(this, "default_bio")
        targetBio = intent.getStringExtra("user_bio") ?: defaultBio
        targetLangs = intent.getStringArrayListExtra("user_langs") ?: arrayListOf("🇬🇧 English")

        val btnBack = findViewById<TextView>(R.id.btnUserProfileBack)
        val tvHeader = findViewById<TextView>(R.id.tvUserProfileHeaderTitle)
        val ivAvatar = findViewById<ImageView>(R.id.ivUserProfileAvatar)
        val tvNick = findViewById<TextView>(R.id.tvUserProfileNick)
        val tvLogin = findViewById<TextView>(R.id.tvUserProfileLogin)
        btnToggleFriend = findViewById(R.id.btnToggleFriend)

        val tvStatXp = findViewById<TextView>(R.id.tvProfileStatXp)
        val tvStatStreak = findViewById<TextView>(R.id.tvProfileStatStreak)
        tvFriendsStat = findViewById(R.id.tvProfileStatFriends)

        val tvBio = findViewById<TextView>(R.id.tvUserProfileBio)
        val layoutLangs = findViewById<LinearLayout>(R.id.layoutUserStudyingLangs)

        // Локализация всех заголовков и плашек
        btnBack.text = Strings.t(this, "back")
        tvHeader.text = Strings.t(this, "user_profile_header")
        findViewById<TextView>(R.id.tvStatsSectionTitle)?.text = Strings.t(this, "stats_title")
        findViewById<TextView>(R.id.tvBioSectionTitle)?.text = Strings.t(this, "bio_title")
        findViewById<TextView>(R.id.tvLangsSectionTitle)?.text = Strings.t(this, "studying_langs_title")
        findViewById<TextView>(R.id.tvLabelStatXp)?.text = Strings.t(this, "stat_total_xp")
        findViewById<TextView>(R.id.tvLabelStatStreak)?.text = Strings.t(this, "stat_streak_days")
        findViewById<TextView>(R.id.tvLabelStatFriends)?.text = Strings.t(this, "stat_friends")

        btnBack.setOnClickListener { finish() }

        Avatar.show(ivAvatar, targetAvatar)
        tvNick.text = targetNick
        tvLogin.text = "@$targetLogin"

        tvStatXp.text = targetXp.toString()
        tvStatStreak.text = targetStreak.toString()
        tvFriendsStat.text = FriendStore.getFriendsCount(this, targetLogin).toString()

        tvBio.text = targetBio

        // Настройка кнопки дружбы
        updateFriendButton()

        btnToggleFriend.setOnClickListener {
            val isNowFriend = FriendStore.toggleFriend(this, myLogin, targetLogin)
            if (isNowFriend) {
                SoundManager.playCorrect(this)
                Toast.makeText(this, "$targetNick " + Strings.t(this, "friend_added"), Toast.LENGTH_SHORT).show()
            } else {
                SoundManager.playClick(this)
                Toast.makeText(this, "$targetNick " + Strings.t(this, "friend_removed"), Toast.LENGTH_SHORT).show()
            }
            updateFriendButton()
            tvFriendsStat.text = FriendStore.getFriendsCount(this, targetLogin).toString()
        }

        // Рендеринг карточек изучаемых языков
        layoutLangs.removeAllViews()
        val density = resources.displayMetrics.density

        for (langItem in targetLangs) {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                val pad = (14 * density).toInt()
                setPadding(pad, pad, pad, pad)
                background = ContextCompat.getDrawable(this@UserProfileActivity, R.drawable.card_bg)
                val lp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                lp.bottomMargin = (10 * density).toInt()
                layoutParams = lp
            }

            val rowTop = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
            }

            val tvLangName = TextView(this).apply {
                text = langItem
                textSize = 16f
                setTypeface(null, Typeface.BOLD)
                setTextColor(ContextCompat.getColor(this@UserProfileActivity, R.color.text_main))
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }

            val tvProgressBadge = TextView(this).apply {
                text = Strings.t(this@UserProfileActivity, "user_section_badge", 2, 60)
                textSize = 12f
                setTextColor(ContextCompat.getColor(this@UserProfileActivity, R.color.accent))
                setTypeface(null, Typeface.BOLD)
            }

            rowTop.addView(tvLangName)
            rowTop.addView(tvProgressBadge)
            card.addView(rowTop)

            val pb = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
                max = 100
                progress = 60
                val lp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    (8 * density).toInt()
                )
                lp.topMargin = (8 * density).toInt()
                layoutParams = lp
                progressTintList = ContextCompat.getColorStateList(this@UserProfileActivity, R.color.duo_green)
            }

            card.addView(pb)
            layoutLangs.addView(card)
        }
    }

    private fun updateFriendButton() {
        if (targetLogin == myLogin) {
            btnToggleFriend.text = Strings.t(this, "btn_is_you")
            btnToggleFriend.isEnabled = false
            btnToggleFriend.background = ContextCompat.getDrawable(this, R.drawable.btn_duo_gray_3d)
            return
        }

        val isFriend = FriendStore.isFriend(this, myLogin, targetLogin)
        if (isFriend) {
            btnToggleFriend.text = Strings.t(this, "btn_in_friends")
            btnToggleFriend.background = ContextCompat.getDrawable(this, R.drawable.btn_duo_gray_3d)
            btnToggleFriend.setTextColor(ContextCompat.getColor(this, R.color.text_main))
        } else {
            btnToggleFriend.text = Strings.t(this, "btn_add_friend")
            btnToggleFriend.background = ContextCompat.getDrawable(this, R.drawable.btn_duo_green_rect_3d)
            btnToggleFriend.setTextColor(Color.WHITE)
        }
    }
}
