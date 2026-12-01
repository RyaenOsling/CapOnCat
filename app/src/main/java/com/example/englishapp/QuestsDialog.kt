package com.example.englishapp

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat

object QuestsDialog {

    fun show(activity: Activity, onDismiss: (() -> Unit)? = null) {
        val login = Storage.getCurrent(activity)
        if (login.isEmpty()) return

        val view = LayoutInflater.from(activity).inflate(R.layout.dialog_quests, null)
        val dialog = AlertDialog.Builder(activity)
            .setView(view)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val tvTitle = view.findViewById<TextView>(R.id.tvQuestsTitle)
        val tvSub = view.findViewById<TextView>(R.id.tvQuestsSub)
        val btnClose = view.findViewById<TextView>(R.id.btnQuestsClose)
        val layoutList = view.findViewById<LinearLayout>(R.id.layoutQuestsList)

        tvTitle.text = "🎯 " + Strings.t(activity, "quests_title")
        tvSub.text = Strings.t(activity, "quests_sub")

        btnClose.setOnClickListener {
            dialog.dismiss()
        }

        fun refreshList() {
            layoutList.removeAllViews()
            val quests = QuestStore.getQuests(activity, login)

            for (q in quests) {
                val card = LinearLayout(activity).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(
                        (14 * resources.displayMetrics.density).toInt(),
                        (12 * resources.displayMetrics.density).toInt(),
                        (14 * resources.displayMetrics.density).toInt(),
                        (12 * resources.displayMetrics.density).toInt()
                    )
                    background = ContextCompat.getDrawable(activity, R.drawable.card_bg)
                    val lp = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    lp.bottomMargin = (10 * resources.displayMetrics.density).toInt()
                    layoutParams = lp
                }

                // Верхний ряд: Название + Награда
                val rowTop = LinearLayout(activity).apply {
                    orientation = LinearLayout.HORIZONTAL
                }

                val tvName = TextView(activity).apply {
                    text = q.title
                    textSize = 15f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(ContextCompat.getColor(activity, R.color.text_main))
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                }

                val tvReward = TextView(activity).apply {
                    text = "+${q.rewardGems} 💎"
                    textSize = 14f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(ContextCompat.getColor(activity, R.color.duo_blue))
                }

                rowTop.addView(tvName)
                rowTop.addView(tvReward)
                card.addView(rowTop)

                // Прогресс бар + Текст прогресса
                val rowMid = LinearLayout(activity).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = android.view.Gravity.CENTER_VERTICAL
                    val lp = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    lp.topMargin = (8 * resources.displayMetrics.density).toInt()
                    layoutParams = lp
                }

                val pb = ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal).apply {
                    max = q.target
                    progress = q.current.coerceAtMost(q.target)
                    layoutParams = LinearLayout.LayoutParams(0, (10 * resources.displayMetrics.density).toInt(), 1f)
                }

                val tvProgress = TextView(activity).apply {
                    text = "${q.current.coerceAtMost(q.target)} / ${q.target}"
                    textSize = 12f
                    setTextColor(ContextCompat.getColor(activity, R.color.text_secondary))
                    val lp = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    lp.marginStart = (8 * resources.displayMetrics.density).toInt()
                    layoutParams = lp
                }

                rowMid.addView(pb)
                rowMid.addView(tvProgress)
                card.addView(rowMid)

                // Кнопка действия
                val btnAction = Button(activity).apply {
                    val lp = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        (40 * resources.displayMetrics.density).toInt()
                    )
                    lp.topMargin = (10 * resources.displayMetrics.density).toInt()
                    layoutParams = lp
                    textSize = 13f
                    setTypeface(null, Typeface.BOLD)

                    when {
                        q.isClaimed -> {
                            text = Strings.t(activity, "claimed")
                            isEnabled = false
                            setBackgroundColor(ContextCompat.getColor(activity, R.color.duo_gray))
                            setTextColor(ContextCompat.getColor(activity, R.color.duo_gray_text))
                        }
                        q.isCompleted -> {
                            text = "🎁 " + Strings.t(activity, "claim") + " (+${q.rewardGems} 💎)"
                            isEnabled = true
                            background = ContextCompat.getDrawable(activity, R.drawable.btn_duo_yellow_3d)
                            setTextColor(Color.WHITE)
                            setOnClickListener {
                                QuestStore.claimQuest(activity, login, q.id)
                                SoundManager.playClaim(activity)
                                Toast.makeText(activity, "🎉 +${q.rewardGems} 💎!", Toast.LENGTH_SHORT).show()
                                refreshList()
                                onDismiss?.invoke()
                            }
                        }
                        else -> {
                            text = Strings.t(activity, "in_progress", q.progressPercent)
                            isEnabled = false
                            setBackgroundColor(ContextCompat.getColor(activity, R.color.duo_gray))
                            setTextColor(ContextCompat.getColor(activity, R.color.duo_gray_text))
                        }
                    }
                }

                card.addView(btnAction)
                layoutList.addView(card)
            }
        }

        refreshList()
        dialog.setOnDismissListener { onDismiss?.invoke() }
        dialog.show()
    }
}
