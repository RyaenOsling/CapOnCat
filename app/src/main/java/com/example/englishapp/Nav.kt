package com.example.englishapp

import android.app.Activity
import android.content.Intent
import android.graphics.Typeface
import android.widget.TextView
import androidx.core.content.ContextCompat

// Навигация: нижняя 5-кнопочная панель и верхняя кнопка «← Меню»
object Nav {

    // Нижняя панель: Меню (Дорожка), Задания, Словарь, Топ, Профиль
    fun setup(activity: Activity) {
        val appLang = Storage.getLang(activity)

        val tvMenu = activity.findViewById<TextView>(R.id.tabMenu)
        val tvQuests = activity.findViewById<TextView>(R.id.tabQuests)
        val tvDictionary = activity.findViewById<TextView>(R.id.tabDictionary)
        val tvTop = activity.findViewById<TextView>(R.id.tabTop)
        val tvProfile = activity.findViewById<TextView>(R.id.tabProfile)

        if (tvMenu != null) {
            tvMenu.text = if (appLang == "en") "🏠\nHome" else "🏠\nГлавная"
            if (activity is MainActivity) {
                highlightTab(activity, tvMenu)
            } else {
                tvMenu.setOnClickListener {
                    SoundManager.playClick(activity)
                    val intent = Intent(activity, MainActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                    activity.startActivity(intent)
                }
            }
        }

        if (tvQuests != null) {
            tvQuests.text = if (appLang == "en") "🎯\nQuests" else "🎯\nЗадания"
            tvQuests.setOnClickListener {
                SoundManager.playClick(activity)
                QuestsDialog.show(activity) {
                    if (activity is MainActivity) {
                        activity.refreshUi()
                    }
                }
            }
        }

        if (tvDictionary != null) {
            tvDictionary.text = if (appLang == "en") "📖\nWords" else "📖\nСловарь"
            if (activity is DictionaryActivity) {
                highlightTab(activity, tvDictionary)
            } else {
                tvDictionary.setOnClickListener {
                    SoundManager.playClick(activity)
                    val intent = Intent(activity, DictionaryActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                    activity.startActivity(intent)
                }
            }
        }

        if (tvTop != null) {
            tvTop.text = if (appLang == "en") "🏆\nTop" else "🏆\nТоп"
            if (activity is TopActivity) {
                highlightTab(activity, tvTop)
            } else {
                tvTop.setOnClickListener {
                    SoundManager.playClick(activity)
                    val intent = Intent(activity, TopActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                    activity.startActivity(intent)
                }
            }
        }

        if (tvProfile != null) {
            tvProfile.text = if (appLang == "en") "👤\nProfile" else "👤\nПрофиль"
            if (activity is ProfileActivity) {
                highlightTab(activity, tvProfile)
            } else {
                tvProfile.setOnClickListener {
                    SoundManager.playClick(activity)
                    val intent = Intent(activity, ProfileActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                    activity.startActivity(intent)
                }
            }
        }
    }

    private fun highlightTab(activity: Activity, tv: TextView) {
        tv.setTypeface(null, Typeface.BOLD)
        tv.setTextColor(ContextCompat.getColor(activity, R.color.duo_green))
    }

    // Верхняя кнопка «← Меню»: возврат в главное меню
    fun setupTop(activity: Activity) {
        val btn = activity.findViewById<TextView>(R.id.btnTopMenu) ?: return
        btn.text = Strings.t(activity, "back_menu")
        btn.setOnClickListener {
            SoundManager.playClick(activity)
            val intent = Intent(activity, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            activity.startActivity(intent)
        }
    }
}
