package com.example.englishapp

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class AddStoryActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_story)

        Nav.setupTop(this)

        // Язык берём из Intent
        val language = intent.getStringExtra("language") ?: "English"

        val tvAddTitle = findViewById<TextView>(R.id.tvAddTitle)
        val etStoryTitle = findViewById<EditText>(R.id.etStoryTitle)
        val etStoryText = findViewById<EditText>(R.id.etStoryText)
        val btnSave = findViewById<Button>(R.id.btnSaveStory)

        tvAddTitle.text = Strings.t(this, "new_story_for", language)
        etStoryTitle.hint = Strings.t(this, "story_title_hint")
        etStoryText.hint = Strings.t(this, "story_text_hint")
        btnSave.text = Strings.t(this, "save")

        btnSave.setOnClickListener {
            val title = etStoryTitle.text.toString().trim()
            val text = etStoryText.text.toString().trim()

            // Проверка полей: показываем ошибки сразу в обоих
            var ok = true
            if (title.length < 3) {
                etStoryTitle.error = Strings.t(this, "story_title_short")
                ok = false
            }
            if (text.length < 10) {
                etStoryText.error = Strings.t(this, "story_text_short")
                ok = false
            }
            if (!ok) {
                SoundManager.playWrong(this)
                Toast.makeText(this, Strings.t(this, "check_form_fields"), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            Storage.addStory(this, Story(title, language, text))
            SoundManager.playCorrect(this)
            Toast.makeText(this, Strings.t(this, "story_saved"), Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
