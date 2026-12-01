package com.example.englishapp

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView

// Одна карточка: три строки текста
class CardItem(
    val title: String,
    val line2: String,
    val line3: String
)

// Общий адаптер карточек: языки, истории, слова словаря
class StoryAdapter(
    private val context: Context,
    private val items: List<CardItem>
) : BaseAdapter() {

    override fun getCount(): Int = items.size

    override fun getItem(position: Int): Any = items[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView
            ?: LayoutInflater.from(context).inflate(R.layout.item_story, parent, false)
        val item = items[position]

        val tvTitle = view.findViewById<TextView>(R.id.tvCardTitle)
        val tvLine2 = view.findViewById<TextView>(R.id.tvCardLine2)
        val tvLine3 = view.findViewById<TextView>(R.id.tvCardLine3)

        tvTitle.text = item.title
        tvLine2.text = item.line2
        tvLine3.text = item.line3

        // Пустые строки прячем
        tvLine2.visibility = if (item.line2.isEmpty()) View.GONE else View.VISIBLE
        tvLine3.visibility = if (item.line3.isEmpty()) View.GONE else View.VISIBLE

        return view
    }
}
