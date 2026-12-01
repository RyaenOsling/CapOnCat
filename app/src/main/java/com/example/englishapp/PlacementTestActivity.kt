package com.example.englishapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

/**
 * Адаптивный тест из 15 вопросов для определения уровня.
 * При результате ≥ 60% → currentLessonId = 3 (3-й раздел).
 * При результате ≥ 40% → currentLessonId = 2 (2-й раздел).
 * Иначе             → currentLessonId = 1 (с самого начала).
 */
class PlacementTestActivity : AppCompatActivity() {

    private val totalQuestions = 15
    private lateinit var courseId: String
    private lateinit var login: String

    private var questions: List<Question> = listOf()
    private var index = 0
    private var correct = 0
    private var answered = false

    private lateinit var progressBar: ProgressBar
    private lateinit var tvCounter: TextView
    private lateinit var tvPrompt: TextView
    private lateinit var tvWord: TextView
    private lateinit var tvResult: TextView
    private lateinit var btnNext: Button
    private lateinit var optButtons: List<Button>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_placement_test)

        courseId = intent.getStringExtra("course_id") ?: run { finish(); return }
        login = Storage.getCurrent(this)

        progressBar = findViewById(R.id.progressPlacement)
        tvCounter = findViewById(R.id.tvPlacementCounter)
        tvPrompt = findViewById(R.id.tvPlacementPrompt)
        tvWord = findViewById(R.id.tvPlacementWord)
        tvResult = findViewById(R.id.tvPlacementResult)
        btnNext = findViewById(R.id.btnPlacementNext)
        optButtons = listOf(
            findViewById(R.id.btnPOpt1),
            findViewById(R.id.btnPOpt2),
            findViewById(R.id.btnPOpt3),
            findViewById(R.id.btnPOpt4)
        )

        val course = CourseCatalog.find(courseId)!!
        progressBar.max = totalQuestions

        // Заголовок
        findViewById<TextView>(R.id.tvPlacementTitle).text = Strings.t(this, "placement_test_title")

        questions = buildQuestions(course)

        optButtons.forEach { btn ->
            btn.setOnClickListener { checkAnswer(btn.text.toString()) }
        }
        btnNext.setOnClickListener {
            index++
            if (index >= questions.size) finishTest() else showQuestion()
        }

        showQuestion()
    }

    private fun buildQuestions(course: Course): List<Question> {
        val langName = course.targetName
        val all = WordBank.words(langName)
        val chosen = all.shuffled().take(totalQuestions)
        val list = ArrayList<Question>()
        for ((i, pair) in chosen.withIndex()) {
            val foreign = pair.first
            val native = pair.second
            val type = if (i % 2 == 0) 0 else 1
            val q = when (type) {
                0 -> Question(
                    0,
                    Strings.t(this, "prompt_choose_translation"),
                    foreign,
                    native,
                    makeOptions(native, all.map { it.second })
                )
                else -> Question(
                    1,
                    Strings.t(this, "prompt_choose_word", langName),
                    native,
                    foreign,
                    makeOptions(foreign, all.map { it.first })
                )
            }
            list.add(q)
        }
        return list
    }

    private fun makeOptions(correct: String, pool: List<String>): List<String> {
        val others = pool.filter { it != correct }.shuffled().take(3)
        val list = (others + correct).toMutableList()
        while (list.size < 4) {
            list.add("—")
        }
        return list.shuffled()
    }

    private fun showQuestion() {
        answered = false
        val q = questions[index]
        progressBar.progress = index
        tvCounter.text = "${index + 1} / $totalQuestions"
        tvPrompt.text = q.prompt
        tvWord.text = q.shown
        tvResult.text = ""
        btnNext.visibility = View.GONE

        for (i in optButtons.indices) {
            optButtons[i].text = q.options[i]
            optButtons[i].isEnabled = true
            optButtons[i].setBackgroundColor(ContextCompat.getColor(this, R.color.surface))
        }
    }

    private fun checkAnswer(given: String) {
        if (answered) return
        answered = true
        val q = questions[index]
        val cleanGiven = given.trim().lowercase().replace(Regex("[.,!?:;¿¡]"), "")
        val cleanExpected = q.answer.trim().lowercase().replace(Regex("[.,!?:;¿¡]"), "")
        val ok = cleanGiven == cleanExpected

        if (ok) {
            correct++
            SoundManager.playCorrect(this)
            tvResult.text = "✓ " + Strings.t(this, "awesome")
            tvResult.setTextColor(ContextCompat.getColor(this, R.color.accent))
        } else {
            SoundManager.playWrong(this)
            tvResult.text = "✗ ${q.answer}"
            tvResult.setTextColor(ContextCompat.getColor(this, R.color.danger))
        }
        optButtons.forEach { it.isEnabled = false }
        btnNext.text = if (index == questions.size - 1)
            Strings.t(this, "finish")
        else
            Strings.t(this, "next")
        btnNext.visibility = View.VISIBLE
        progressBar.progress = index + 1
    }

    private fun finishTest() {
        val percent = correct * 100 / totalQuestions
        val lessonId = when {
            percent >= 60 -> 3
            percent >= 40 -> 2
            else -> 1
        }

        SoundManager.playVictory(this)
        val uc = CourseApi.enrollCourse(this, login, courseId)
        CourseStore.setLesson(this, uc.id, lessonId)

        val sectionMsg = Strings.t(this, "placement_start_section", lessonId)

        AlertDialog.Builder(this)
            .setTitle(Strings.t(this, "placement_test_completed"))
            .setMessage(Strings.t(this, "placement_test_result", correct, totalQuestions, percent, sectionMsg))
            .setCancelable(false)
            .setPositiveButton(Strings.t(this, "start_learning_btn")) { _, _ ->
                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                startActivity(intent)
                finish()
            }
            .show()
    }
}
