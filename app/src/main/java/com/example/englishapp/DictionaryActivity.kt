package com.example.englishapp

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class DictionaryActivity : AppCompatActivity() {

    private lateinit var tvDictionaryTitle: TextView
    private lateinit var tvDictionaryDeleteHint: TextView
    private lateinit var etWord: EditText
    private lateinit var etTranslation: EditText
    private lateinit var btnAddWord: Button
    private lateinit var listWords: ListView
    private var words: List<Pair<String, String>> = listOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dictionary)

        Nav.setup(this)

        tvDictionaryTitle = findViewById(R.id.tvDictionaryTitle)
        tvDictionaryDeleteHint = findViewById(R.id.tvDictionaryDeleteHint)
        etWord = findViewById(R.id.etWord)
        etTranslation = findViewById(R.id.etTranslation)
        btnAddWord = findViewById(R.id.btnAddWord)
        listWords = findViewById(R.id.listWords)

        // Локализация текстов
        tvDictionaryTitle.text = Strings.t(this, "dictionary_title")
        tvDictionaryDeleteHint.text = Strings.t(this, "dictionary_hint_delete")
        etWord.hint = Strings.t(this, "dictionary_word_hint")
        etTranslation.hint = Strings.t(this, "dictionary_trans_hint")
        btnAddWord.text = Strings.t(this, "dictionary_add_btn")

        // Добавление слова
        btnAddWord.setOnClickListener {
            val word = etWord.text.toString().trim()
            val translation = etTranslation.text.toString().trim()

            var ok = true
            if (word.isEmpty()) {
                etWord.error = Strings.t(this, "enter_word_error")
                ok = false
            }
            if (translation.isEmpty()) {
                etTranslation.error = Strings.t(this, "enter_trans_error")
                ok = false
            }
            if (!ok) {
                Toast.makeText(this, Strings.t(this, "dictionary_fill_both"), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val login = Storage.getCurrent(this)
            Storage.addWord(this, login, word, translation)
            SoundManager.playCorrect(this)
            QuestStore.recordWordReviewed(this, login)

            etWord.setText("")
            etTranslation.setText("")
            Toast.makeText(this, Strings.t(this, "dictionary_word_added"), Toast.LENGTH_SHORT).show()
            loadList()
        }

        // Долгое нажатие: удаление слова
        listWords.setOnItemLongClickListener { _, _, position, _ ->
            SoundManager.playClick(this)
            AlertDialog.Builder(this)
                .setTitle(Strings.t(this, "dictionary_delete_q"))
                .setMessage(words[position].first)
                .setPositiveButton(Strings.t(this, "delete")) { _, _ ->
                    val login = Storage.getCurrent(this)
                    Storage.removeWord(this, login, position)
                    loadList()
                }
                .setNegativeButton(Strings.t(this, "no"), null)
                .show()
            true
        }
    }

    override fun onResume() {
        super.onResume()
        loadList()
    }

    // Загрузить словарь текущего пользователя в список
    private fun loadList() {
        val login = Storage.getCurrent(this)
        words = Storage.getWords(this, login)

        val items = ArrayList<CardItem>()
        for (pair in words) {
            items.add(CardItem(pair.first, pair.second, ""))
        }
        listWords.adapter = StoryAdapter(this, items)
    }
}
