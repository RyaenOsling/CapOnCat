package com.example.englishapp

import android.app.Activity
import android.graphics.Typeface
import android.view.LayoutInflater
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat

object GuidebookDialog {

    fun show(activity: Activity, courseId: String, lessonId: Int) {
        val appLang = Storage.getLang(activity)
        val lessonWords = WordBank.getWordsForLesson(courseId, lessonId)
        val course = CourseCatalog.find(courseId)
        val targetName = course?.targetName ?: "Language"

        val view = LayoutInflater.from(activity).inflate(R.layout.dialog_quests, null)
        val dialog = AlertDialog.Builder(activity)
            .setView(view)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val tvTitle = view.findViewById<TextView>(R.id.tvQuestsTitle)
        val tvSub = view.findViewById<TextView>(R.id.tvQuestsSub)
        val btnClose = view.findViewById<TextView>(R.id.btnQuestsClose)
        val layoutList = view.findViewById<LinearLayout>(R.id.layoutQuestsList)

        tvTitle.text = "📖 " + Strings.t(activity, "guidebook_title")
        tvSub.text = Strings.t(activity, "guidebook_desc")

        btnClose.setOnClickListener { dialog.dismiss() }

        for (pair in lessonWords) {
            val card = LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(
                    (16 * resources.displayMetrics.density).toInt(),
                    (12 * resources.displayMetrics.density).toInt(),
                    (16 * resources.displayMetrics.density).toInt(),
                    (12 * resources.displayMetrics.density).toInt()
                )
                background = ContextCompat.getDrawable(activity, R.drawable.card_bg)
                val lp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                lp.bottomMargin = (8 * resources.displayMetrics.density).toInt()
                layoutParams = lp
            }

            val tvForeign = TextView(activity).apply {
                text = pair.first
                textSize = 16f
                setTypeface(null, Typeface.BOLD)
                setTextColor(ContextCompat.getColor(activity, R.color.text_main))
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }

            val tvTranslation = TextView(activity).apply {
                text = pair.second
                textSize = 15f
                setTextColor(ContextCompat.getColor(activity, R.color.text_secondary))
            }

            card.addView(tvForeign)
            card.addView(tvTranslation)
            layoutList.addView(card)
        }

        dialog.show()
    }
}
