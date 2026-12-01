package com.example.englishapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class LanguageActivity : AppCompatActivity() {

    private lateinit var language: String
    private lateinit var listStories: ListView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_language)

        Nav.setupTop(this)

        language = intent.getStringExtra("language") ?: "English"

        val tvLangTitle = findViewById<TextView>(R.id.tvLangTitle)
        val btnPlay = findViewById<Button>(R.id.btnPlay)
        val btnAddStory = findViewById<Button>(R.id.btnAddStory)
        listStories = findViewById(R.id.listStories)

        tvLangTitle.text = language
        btnPlay.text = Strings.t(this, "play")
        btnAddStory.text = Strings.t(this, "new_story")

        // Играть
        btnPlay.setOnClickListener {
            val intent = Intent(this, GameActivity::class.java)
            intent.putExtra("language", language)
            startActivity(intent)
        }

        // Новая история
        btnAddStory.setOnClickListener {
            val intent = Intent(this, AddStoryActivity::class.java)
            intent.putExtra("language", language)
            startActivity(intent)
        }

        // Нажатие на историю: открываем детали
        listStories.setOnItemClickListener { _, _, position, _ ->
            val intent = Intent(this, DetailActivity::class.java)
            intent.putExtra("language", language)
            intent.putExtra("position", position)
            startActivity(intent)
        }
    }

    // Список перезагружаем при возврате (например, после добавления истории)
    override fun onResume() {
        super.onResume()

        val stories = Storage.getStories(this, language)
        val items = ArrayList<CardItem>()
        for (i in stories.indices) {
            val story = stories[i]
            // Начало текста для превью
            val preview = story.text.replace("\n", " ")
            val shortText = if (preview.length > 70) preview.substring(0, 70) + "..." else preview
            val number = String.format(Strings.t(this, "story_n_of"), i + 1, stories.size)
            items.add(CardItem(story.title, shortText, number))
        }
        listStories.adapter = StoryAdapter(this, items)
    }
}
