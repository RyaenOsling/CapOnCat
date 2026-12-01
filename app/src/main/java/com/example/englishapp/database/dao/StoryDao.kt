package com.example.englishapp.database.dao

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import com.example.englishapp.Story

class StoryDao(private val dbProvider: () -> SQLiteDatabase) {

    private val db get() = dbProvider()

    private val defaultStories = listOf(
        Story("My day", "English",
            "Hello! My name is Tom. I get up at seven o'clock. I drink tea and eat bread. Then I go to school. I like my school."),
        Story("The cat", "English",
            "I have a cat. Her name is Mia. Mia is small and white. She likes milk and sleeps on the sofa. Mia is my best friend."),
        Story("Mi familia", "Español",
            "Hola. Me llamo Ana. Tengo una familia pequeña. Mi madre se llama Rosa y mi padre se llama Luis. Vivimos en una casa grande."),
        Story("En el mercado", "Español",
            "Hoy voy al mercado. Compro pan, leche и manzanas. La fruta es muy fresca. Me gusta el mercado."),
        Story("Meine Stadt", "Deutsch",
            "Ich wohne in einer kleinen Stadt. Die Stadt hat einen Park und eine Schule. Am Wochenende gehe ich mit meinem Hund spazieren."),
        Story("Das Frühstück", "Deutsch",
            "Am Morgen esse ich Brot mit Käse. Ich trinke Milch. Mein Bruder trinkt Kaffee. Das Frühstück ist lecker.")
    )

    fun getStories(): List<Story> {
        seedDefaultStoriesIfEmpty()
        val list = mutableListOf<Story>()
        val cursor = db.query(
            "stories",
            arrayOf("title", "language", "text"),
            null, null, null, null, "id ASC"
        )
        while (cursor.moveToNext()) {
            list.add(
                Story(
                    title = cursor.getString(0),
                    language = cursor.getString(1),
                    text = cursor.getString(2)
                )
            )
        }
        cursor.close()
        return list
    }

    fun getStories(language: String): List<Story> {
        seedDefaultStoriesIfEmpty()
        val list = mutableListOf<Story>()
        val cursor = db.query(
            "stories",
            arrayOf("title", "language", "text"),
            "language = ?",
            arrayOf(language),
            null, null, "id ASC"
        )
        while (cursor.moveToNext()) {
            list.add(
                Story(
                    title = cursor.getString(0),
                    language = cursor.getString(1),
                    text = cursor.getString(2)
                )
            )
        }
        cursor.close()
        return list
    }

    fun addStory(story: Story): Long {
        val values = ContentValues().apply {
            put("title", story.title.trim())
            put("language", story.language.trim())
            put("text", story.text.trim())
        }
        return db.insert("stories", null, values)
    }

    fun seedDefaultStoriesIfEmpty() {
        val countCursor = db.rawQuery("SELECT COUNT(*) FROM stories", null)
        var count = 0
        if (countCursor.moveToFirst()) {
            count = countCursor.getInt(0)
        }
        countCursor.close()

        if (count == 0) {
            for (story in defaultStories) {
                val cv = ContentValues().apply {
                    put("title", story.title)
                    put("language", story.language)
                    put("text", story.text)
                }
                db.insert("stories", null, cv)
            }
        }
    }
}
