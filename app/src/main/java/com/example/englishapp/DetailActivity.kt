package com.example.englishapp

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class DetailActivity : AppCompatActivity() {

    private lateinit var language: String
    private var position = 0
    private var stories: List<Story> = listOf()

    private lateinit var tvStoryTitle: TextView
    private lateinit var tvStoryInfo: TextView
    private lateinit var tvStoryText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        Nav.setupTop(this)

        // Данные пришли через Intent
        language = intent.getStringExtra("language") ?: "English"
        position = intent.getIntExtra("position", 0)
        stories = Storage.getStories(this, language)

        tvStoryTitle = findViewById(R.id.tvStoryTitle)
        tvStoryInfo = findViewById(R.id.tvStoryInfo)
        tvStoryText = findViewById(R.id.tvStoryText)
        val btnPrev = findViewById<Button>(R.id.btnPrev)
        val btnNext = findViewById<Button>(R.id.btnNext)
        val btnToList = findViewById<Button>(R.id.btnToList)

        btnPrev.setOnClickListener {
            if (position == 0) {
                Toast.makeText(this, Strings.t(this, "first_story"), Toast.LENGTH_SHORT).show()
            } else {
                SoundManager.playClick(this)
                position--
                showStory()
            }
        }

        btnNext.setOnClickListener {
            if (position >= stories.size - 1) {
                Toast.makeText(this, Strings.t(this, "last_story"), Toast.LENGTH_SHORT).show()
            } else {
                SoundManager.playClick(this)
                position++
                showStory()
            }
        }

        // К списку: просто закрываем экран, под ним страница языка
        btnToList.setOnClickListener {
            finish()
        }

        showStory()
    }

    private fun showStory() {
        if (stories.isEmpty()) return
        if (position >= stories.size) position = 0

        val story = stories[position]
        tvStoryTitle.text = story.title
        tvStoryInfo.text = "$language • " + Strings.t(this, "story_n_of", position + 1, stories.size)
        tvStoryText.text = story.text
    }
}
