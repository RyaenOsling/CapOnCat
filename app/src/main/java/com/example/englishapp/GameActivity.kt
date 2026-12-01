package com.example.englishapp

import android.graphics.Typeface
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import java.util.Locale

// Один вопрос урока.
// type:
// 0: Выбрать перевод (Multiple choice)
// 1: Выбрать слово на изучаемом языке
// 2: Написать перевод
// 3: Написать слово
// 4: Аудио-задание (Listening)
// 5: Конструктор слов (Word Builder)
class Question(
    val type: Int,
    val prompt: String,
    val shown: String,
    val answer: String,
    val options: List<String> = emptyList(),
    val builderWords: List<String> = emptyList()
)

class GameActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var language: String
    private lateinit var login: String
    private var courseId: String = ""
    private var ucId: Int = -1
    private var lessonId: Int = 1
    private var questions: List<Question> = listOf()
    private var index = 0
    private var correct = 0
    private var answered = false
    private var hadAudioTask = false

    private var tts: TextToSpeech? = null
    private var ttsReady = false

    private lateinit var tvCounter: TextView
    private lateinit var progressGame: ProgressBar
    private lateinit var tvPrompt: TextView
    private lateinit var tvWord: TextView
    private lateinit var btnSpeaker: TextView
    private lateinit var layoutOptions: LinearLayout
    private lateinit var layoutWordBuilder: LinearLayout
    private lateinit var layoutSelectedChips: ViewGroup
    private lateinit var layoutAvailableChips: ViewGroup
    private lateinit var btnCheckBuilder: Button
    private lateinit var layoutInput: LinearLayout
    private lateinit var etAnswer: EditText
    private lateinit var btnCheck: Button
    private lateinit var layoutFeedback: LinearLayout
    private lateinit var ivFeedbackMascot: ImageView
    private lateinit var tvResult: TextView
    private lateinit var btnNextQuestion: Button
    private lateinit var optionButtons: List<Button>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)

        Nav.setupTop(this)

        language = intent.getStringExtra("language") ?: "English"
        login = Storage.getCurrent(this)

        courseId = intent.getStringExtra("course_id") ?: ""
        lessonId = intent.getIntExtra("lesson_id", -1)

        val activeUc = CourseStore.getActiveCourse(this, login)
        if (courseId.isEmpty()) {
            if (activeUc != null) {
                courseId = activeUc.courseId
                ucId = activeUc.id
                if (lessonId < 1) lessonId = activeUc.currentLessonId
            }
        } else {
            val uc = CourseStore.findEnrolled(this, login, courseId)
            ucId = uc?.id ?: -1
            if (lessonId < 1) lessonId = uc?.currentLessonId ?: 1
        }

        tts = TextToSpeech(this, this)

        tvCounter = findViewById(R.id.tvCounter)
        progressGame = findViewById(R.id.progressGame)
        tvPrompt = findViewById(R.id.tvPrompt)
        tvWord = findViewById(R.id.tvWord)
        btnSpeaker = findViewById(R.id.btnSpeaker)
        layoutOptions = findViewById(R.id.layoutOptions)
        layoutWordBuilder = findViewById(R.id.layoutWordBuilder)
        layoutSelectedChips = findViewById(R.id.layoutSelectedChips)
        layoutAvailableChips = findViewById(R.id.layoutAvailableChips)
        btnCheckBuilder = findViewById(R.id.btnCheckBuilder)
        layoutInput = findViewById(R.id.layoutInput)
        etAnswer = findViewById(R.id.etAnswer)
        btnCheck = findViewById(R.id.btnCheck)
        layoutFeedback = findViewById(R.id.layoutFeedback)
        ivFeedbackMascot = findViewById(R.id.ivFeedbackMascot)
        tvResult = findViewById(R.id.tvResult)
        btnNextQuestion = findViewById(R.id.btnNextQuestion)
        optionButtons = listOf(
            findViewById(R.id.btnOpt1),
            findViewById(R.id.btnOpt2),
            findViewById(R.id.btnOpt3),
            findViewById(R.id.btnOpt4)
        )

        etAnswer.hint = Strings.t(this, "your_answer_hint")
        btnCheck.text = Strings.t(this, "check")
        btnCheckBuilder.text = Strings.t(this, "check")

        btnSpeaker.setOnClickListener {
            val q = questions.getOrNull(index) ?: return@setOnClickListener
            speakForeignWord(if (q.type == 4) q.answer else q.shown)
        }

        for (button in optionButtons) {
            button.setOnClickListener {
                checkAnswer(button.text.toString())
            }
        }

        btnCheck.setOnClickListener {
            val given = etAnswer.text.toString().trim()
            if (given.isEmpty()) {
                etAnswer.error = Strings.t(this, "enter_answer")
                return@setOnClickListener
            }
            checkAnswer(given)
        }

        btnCheckBuilder.setOnClickListener {
            val assembled = getAssembledAnswer()
            if (assembled.isEmpty()) {
                return@setOnClickListener
            }
            checkAnswer(assembled)
        }

        btnNextQuestion.setOnClickListener {
            index++
            if (index >= questions.size) {
                finishLesson()
            } else {
                showQuestion()
            }
        }

        questions = buildQuestions()
        progressGame.max = questions.size
        showQuestion()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            ttsReady = true
            updateTtsLanguage()
        }
    }

    private fun updateTtsLanguage() {
        val loc = when {
            courseId.contains("_es") || language.equals("Español", true) -> Locale("es", "ES")
            courseId.contains("_de") || language.equals("Deutsch", true) -> Locale.GERMAN
            courseId.contains("_ru") || language.equals("Russian", true) -> Locale("ru", "RU")
            courseId.contains("_ja") || language.equals("Japanese", true) -> Locale.JAPANESE
            else -> Locale.ENGLISH
        }
        tts?.language = loc
    }

    private fun speakForeignWord(word: String) {
        if (!ttsReady) return
        val clean = word.replace(Regex("\\(.*\\)"), "").trim()
        tts?.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "duo_tts")
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }

    private fun buildQuestions(): List<Question> {
        val lessonWords = if (courseId.isNotEmpty()) {
            WordBank.getWordsForLesson(courseId, lessonId)
        } else {
            WordBank.words(language)
        }
        val poolAll = if (courseId.isNotEmpty()) WordBank.wordsByCourseId(courseId) else lessonWords

        val appLang = Storage.getLang(this)
        val course = CourseCatalog.find(courseId)
        val targetName = course?.targetName ?: language

        val list = ArrayList<Question>()
        val shuffled = lessonWords.shuffled()

        for (i in shuffled.indices) {
            val pair = shuffled[i]
            val foreign = pair.first
            val native = pair.second

            // Распределяем типы заданий (включая Audio и Word Builder!)
            val type = when (i % 5) {
                0 -> 0 // Выбор перевода
                1 -> 4 // Аудио-задание (Listening)
                2 -> 1 // Выбор на иностранном языке
                3 -> 5 // Конструктор предложений / Word Builder
                else -> 2 // Написание ответа
            }

            when (type) {
                0 -> {
                    val prompt = Strings.t(this, "prompt_choose_translation")
                    list.add(Question(0, prompt, foreign, native, makeOptions(native, poolAll.map { it.second })))
                }
                1 -> {
                    val prompt = Strings.t(this, "prompt_choose_word", targetName)
                    list.add(Question(1, prompt, native, foreign, makeOptions(foreign, poolAll.map { it.first })))
                }
                2 -> {
                    val prompt = Strings.t(this, "prompt_write_translation")
                    list.add(Question(2, prompt, foreign, native))
                }
                4 -> {
                    hadAudioTask = true
                    val prompt = Strings.t(this, "prompt_listen_choose")
                    list.add(Question(4, prompt, foreign, native, makeOptions(native, poolAll.map { it.second })))
                }
                5 -> {
                    val prompt = Strings.t(this, "prompt_assemble")
                    val answerWords = native.split(" ").filter { it.isNotEmpty() }
                    val distractors = poolAll.map { it.second }.filter { it !in answerWords }.shuffled().take(2)
                    val allChips = (answerWords + distractors).shuffled()
                    list.add(Question(5, prompt, foreign, native, builderWords = allChips))
                }
            }
        }

        val limit = Storage.getLessonSize(this)
        return list.take(limit)
    }

    private fun makeOptions(correct: String, pool: List<String>): List<String> {
        val uniqueOthers = pool.filter { !it.equals(correct, ignoreCase = true) }.distinct().shuffled()
        val opts = ArrayList<String>()
        opts.add(correct)
        for (w in uniqueOthers) {
            if (opts.size == 4) break
            opts.add(w)
        }
        while (opts.size < 4) {
            opts.add("—")
        }
        return opts.shuffled()
    }

    private fun showQuestion() {
        answered = false
        val q = questions[index]

        tvCounter.text = "${index + 1} / ${questions.size}"
        progressGame.progress = index
        tvPrompt.text = q.prompt
        tvResult.text = ""
        layoutFeedback.visibility = View.GONE
        btnNextQuestion.visibility = View.GONE

        // Сброс видимости блоков
        layoutOptions.visibility = View.GONE
        layoutInput.visibility = View.GONE
        layoutWordBuilder.visibility = View.GONE
        btnSpeaker.visibility = View.GONE

        when (q.type) {
            0, 1 -> {
                tvWord.text = q.shown
                btnSpeaker.visibility = View.VISIBLE
                layoutOptions.visibility = View.VISIBLE
                for (i in 0..3) {
                    val b = optionButtons[i]
                    b.text = q.options[i]
                    b.isEnabled = true
                    b.setBackgroundColor(ContextCompat.getColor(this, R.color.surface))
                }
                if (q.type == 0) speakForeignWord(q.shown)
            }
            2, 3 -> {
                tvWord.text = q.shown
                btnSpeaker.visibility = View.VISIBLE
                layoutInput.visibility = View.VISIBLE
                etAnswer.setText("")
                etAnswer.isEnabled = true
                btnCheck.isEnabled = true
                speakForeignWord(q.shown)
            }
            4 -> {
                // Аудио-задание: скрываем слово до ответа, показываем кнопку воспроизведения
                tvWord.text = Strings.t(this, "tap_to_listen")
                btnSpeaker.visibility = View.VISIBLE
                layoutOptions.visibility = View.VISIBLE
                for (i in 0..3) {
                    val b = optionButtons[i]
                    b.text = q.options[i]
                    b.isEnabled = true
                    b.setBackgroundColor(ContextCompat.getColor(this, R.color.surface))
                }
                speakForeignWord(q.shown)
            }
            5 -> {
                // Word builder
                tvWord.text = q.shown
                btnSpeaker.visibility = View.VISIBLE
                layoutWordBuilder.visibility = View.VISIBLE
                setupWordBuilder(q.builderWords)
                updateBuilderCheckButton()
                speakForeignWord(q.shown)
            }
        }
    }

    private fun setupWordBuilder(chips: List<String>) {
        layoutSelectedChips.removeAllViews()
        layoutAvailableChips.removeAllViews()

        for (word in chips) {
            val chipView = TextView(this).apply {
                text = word
                textSize = 15f
                setTypeface(null, Typeface.BOLD)
                setTextColor(ContextCompat.getColor(this@GameActivity, R.color.text_main))
                background = ContextCompat.getDrawable(this@GameActivity, R.drawable.bg_word_tile)
                val padH = (12 * resources.displayMetrics.density).toInt()
                val padV = (8 * resources.displayMetrics.density).toInt()
                setPadding(padH, padV, padH, padV)
                val lp = ViewGroup.MarginLayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    val mH = (4 * resources.displayMetrics.density).toInt()
                    val mV = (4 * resources.displayMetrics.density).toInt()
                    setMargins(mH, mV, mH, mV)
                }
                layoutParams = lp
            }

            chipView.setOnClickListener {
                if (answered) return@setOnClickListener
                SoundManager.playClick(this@GameActivity)
                if (chipView.parent == layoutAvailableChips) {
                    layoutAvailableChips.removeView(chipView)
                    layoutSelectedChips.addView(chipView)
                } else {
                    layoutSelectedChips.removeView(chipView)
                    layoutAvailableChips.addView(chipView)
                }
                updateBuilderCheckButton()
            }
            layoutAvailableChips.addView(chipView)
        }
    }

    private fun getAssembledAnswer(): String {
        val words = mutableListOf<String>()
        for (i in 0 until layoutSelectedChips.childCount) {
            val child = layoutSelectedChips.getChildAt(i)
            if (child is TextView) {
                words.add(child.text.toString())
            }
        }
        return words.joinToString(" ").trim()
    }

    private fun updateBuilderCheckButton() {
        val hasChips = layoutSelectedChips.childCount > 0
        btnCheckBuilder.isEnabled = !answered && hasChips
    }

    private fun checkAnswer(given: String) {
        if (answered) return
        answered = true

        val q = questions[index]
        val cleanGiven = given.trim().lowercase().replace(Regex("[.,!?:;¿¡]"), "")
        val cleanExpected = q.answer.trim().lowercase().replace(Regex("[.,!?:;¿¡]"), "")
        val isCorrect = cleanGiven == cleanExpected

        layoutFeedback.visibility = View.VISIBLE
        if (isCorrect) {
            correct++
            SoundManager.playCorrect(this)
            ivFeedbackMascot.setImageResource(R.drawable.cat_celebrate)
            tvResult.text = "✓ " + Strings.t(this, "awesome")
            tvResult.setTextColor(ContextCompat.getColor(this, R.color.duo_green))
        } else {
            SoundManager.playWrong(this)
            ivFeedbackMascot.setImageResource(R.drawable.cat_default)
            tvResult.text = "✗ " + Strings.t(this, "correct_answer_is") + q.answer
            tvResult.setTextColor(ContextCompat.getColor(this, R.color.danger))
        }

        // Если это было аудио-задание, показываем исходное слово
        if (q.type == 4) {
            tvWord.text = "${q.shown} = ${q.answer}"
        }

        // Блокируем варианты
        optionButtons.forEach { it.isEnabled = false }
        etAnswer.isEnabled = false
        btnCheck.isEnabled = false
        btnCheckBuilder.isEnabled = false

        btnNextQuestion.text = if (index == questions.size - 1) {
            Strings.t(this, "finish")
        } else {
            Strings.t(this, "next")
        }
        btnNextQuestion.visibility = View.VISIBLE
        progressGame.progress = index + 1
    }

    private fun finishLesson() {
        val total = questions.size
        val xp = correct * 10
        val percent = if (total > 0) correct * 100 / total else 0

        var unlockMsg = ""

        if (ucId >= 0) {
            CourseStore.addXp(this, ucId, xp)
            val uc = CourseStore.getEnrolled(this, login).firstOrNull { it.id == ucId }
            if (uc != null) {
                // Если урок сдан на >= 60%, открываем следующий!
                if (lessonId == uc.currentLessonId && percent >= 60) {
                    val nextLesson = lessonId + 1
                    CourseStore.setLesson(this, ucId, nextLesson)
                    unlockMsg = Strings.t(this, "next_lesson_unlocked")
                }
            }
        }

        Storage.addXp(this, login, language, xp)
        Storage.saveBest(this, login, language, percent)

        // Записываем выполнение ежедневного задания!
        QuestStore.recordLessonCompleted(this, login, xp, hadAudioTask)

        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_lesson_finish, null)
        val ivFinishMascot = dialogView.findViewById<ImageView>(R.id.ivFinishMascot)
        val tvFinishTitle = dialogView.findViewById<TextView>(R.id.tvFinishTitle)
        val tvFinishStats = dialogView.findViewById<TextView>(R.id.tvFinishStats)
        val tvFinishXp = dialogView.findViewById<TextView>(R.id.tvFinishXp)
        val tvFinishUnlock = dialogView.findViewById<TextView>(R.id.tvFinishUnlock)
        val btnDone = dialogView.findViewById<Button>(R.id.btnFinishDone)
        val btnRetry = dialogView.findViewById<Button>(R.id.btnFinishRetry)

        btnDone.text = Strings.t(this, "done")
        btnRetry.text = Strings.t(this, "retry")

        if (percent >= 60) {
            SoundManager.playVictory(this)
            ivFinishMascot.setImageResource(R.drawable.cat_celebrate)
            tvFinishTitle.text = Strings.t(this, "lesson_completed")
        } else {
            SoundManager.playDefeat(this)
            ivFinishMascot.setImageResource(R.drawable.cat_default)
            tvFinishTitle.text = Strings.t(this, "lesson_retry_title")
        }

        tvFinishStats.text = "${Strings.t(this, "correct_count")}: $correct / $total"
        tvFinishXp.text = "⚡ +$xp XP"

        if (unlockMsg.isNotEmpty()) {
            tvFinishUnlock.visibility = View.VISIBLE
            tvFinishUnlock.text = unlockMsg.trim()
        } else {
            tvFinishUnlock.visibility = View.GONE
        }

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        btnDone.setOnClickListener {
            dialog.dismiss()
            finish()
        }

        btnRetry.setOnClickListener {
            dialog.dismiss()
            recreate()
        }

        dialog.show()
    }
}
