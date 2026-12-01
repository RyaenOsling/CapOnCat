package com.example.englishapp

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class ProfileActivity : AppCompatActivity() {

    private lateinit var login: String
    private lateinit var ivAvatar: ImageView
    private lateinit var tvLevel: TextView
    private lateinit var tvXp: TextView
    private lateinit var tvGems: TextView
    private lateinit var tvStreak: TextView

    // Выбор фото из галереи (разрешения не нужны)
    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            val path = Avatar.save(this, uri, login)
            if (path != null) {
                Storage.setAvatarPath(this, login, path)
                Avatar.show(ivAvatar, path)
            } else {
                Toast.makeText(this, Strings.t(this, "photo_error"), Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        Nav.setup(this)

        login = Storage.getCurrent(this)

        ivAvatar = findViewById(R.id.ivAvatar)
        tvLevel = findViewById(R.id.tvLevel)
        tvXp = findViewById(R.id.tvXp)
        tvGems = findViewById(R.id.tvGems)
        tvStreak = findViewById(R.id.tvStreak)
        val btnPickPhoto = findViewById<Button>(R.id.btnPickPhoto)
        val tvLogin = findViewById<TextView>(R.id.tvLogin)
        val tvNickLabel = findViewById<TextView>(R.id.tvNickLabel)
        val etNick = findViewById<EditText>(R.id.etNick)
        val btnSaveNick = findViewById<Button>(R.id.btnSaveNick)
        val tvLangLabel = findViewById<TextView>(R.id.tvLangLabel)
        val rgLang = findViewById<RadioGroup>(R.id.rgLang)
        val tvSizeLabel = findViewById<TextView>(R.id.tvSizeLabel)
        val rgSize = findViewById<RadioGroup>(R.id.rgSize)
        val tvThemeLabel = findViewById<TextView>(R.id.tvThemeLabel)
        val rgTheme = findViewById<RadioGroup>(R.id.rgTheme)
        val tvSoundLabel = findViewById<TextView>(R.id.tvSoundLabel)
        val rgSound = findViewById<RadioGroup>(R.id.rgSound)
        val rbSoundOn = findViewById<RadioButton>(R.id.rbSoundOn)
        val rbSoundOff = findViewById<RadioButton>(R.id.rbSoundOff)
        val tvCoursesLabel = findViewById<TextView>(R.id.tvCoursesLabel)
        val btnReset = findViewById<Button>(R.id.btnReset)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        // Тексты на выбранном языке
        btnPickPhoto.text = Strings.t(this, "choose_photo")
        tvLogin.text = "${Strings.t(this, "login_label")}$login"
        tvNickLabel.text = Strings.t(this, "nick_label")
        btnSaveNick.text = Strings.t(this, "save")
        tvLangLabel.text = Strings.t(this, "app_language")
        tvSizeLabel.text = Strings.t(this, "lesson_size")
        tvThemeLabel.text = Strings.t(this, "theme")
        findViewById<RadioButton>(R.id.rbThemeAuto).text = Strings.t(this, "theme_auto")
        findViewById<RadioButton>(R.id.rbThemeLight).text = Strings.t(this, "theme_light")
        findViewById<RadioButton>(R.id.rbThemeDark).text = Strings.t(this, "theme_dark")

        tvSoundLabel.text = Strings.t(this, "sound_effects")
        rbSoundOn.text = Strings.t(this, "sound_on")
        rbSoundOff.text = Strings.t(this, "sound_off")
        tvCoursesLabel.text = Strings.t(this, "manage_courses")

        btnReset.text = Strings.t(this, "reset")
        btnLogout.text = Strings.t(this, "logout")

        etNick.setText(Storage.getNick(this, login))
        Avatar.show(ivAvatar, Storage.getAvatarPath(this, login))
        updateStats()
        updateCourseManagement()

        // Выбор фото
        btnPickPhoto.setOnClickListener {
            pickImage.launch("image/*")
        }
        ivAvatar.setOnClickListener {
            pickImage.launch("image/*")
        }

        // Смена ника
        btnSaveNick.setOnClickListener {
            val nick = etNick.text.toString().trim()
            if (nick.length !in 3..12) {
                etNick.error = Strings.t(this, "nick_len_error")
                return@setOnClickListener
            }
            Storage.setNick(this, login, nick)
            SoundManager.playClick(this)
            Toast.makeText(this, Strings.t(this, "nick_saved"), Toast.LENGTH_SHORT).show()
        }

        // Язык приложения (сначала ставим выбранную кнопку, потом слушатель)
        if (Storage.getLang(this) == "en") {
            rgLang.check(R.id.rbEn)
        } else {
            rgLang.check(R.id.rbRu)
        }
        rgLang.setOnCheckedChangeListener { _, checkedId ->
            val newLang = if (checkedId == R.id.rbEn) "en" else "ru"
            if (newLang != Storage.getLang(this)) {
                Storage.setLang(this, newLang)
                // Перезапуск приложения, чтобы язык обновился везде
                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
        }

        // Число вопросов в уроке
        if (Storage.getLessonSize(this) == 10) {
            rgSize.check(R.id.rbSize10)
        } else {
            rgSize.check(R.id.rbSize5)
        }
        rgSize.setOnCheckedChangeListener { _, checkedId ->
            val size = if (checkedId == R.id.rbSize10) 10 else 5
            Storage.setLessonSize(this, size)
            SoundManager.playClick(this)
        }

        // Тема оформления
        when (Storage.getTheme(this)) {
            "light" -> rgTheme.check(R.id.rbThemeLight)
            "dark" -> rgTheme.check(R.id.rbThemeDark)
            else -> rgTheme.check(R.id.rbThemeAuto)
        }
        rgTheme.setOnCheckedChangeListener { _, checkedId ->
            val theme = when (checkedId) {
                R.id.rbThemeLight -> "light"
                R.id.rbThemeDark -> "dark"
                else -> "auto"
            }
            Storage.setTheme(this, theme)
            Storage.applyTheme(this)
            SoundManager.playClick(this)
        }

        // Звуковые эффекты
        if (Storage.isSoundEnabled(this)) {
            rgSound.check(R.id.rbSoundOn)
        } else {
            rgSound.check(R.id.rbSoundOff)
        }
        rgSound.setOnCheckedChangeListener { _, checkedId ->
            val enabled = (checkedId == R.id.rbSoundOn)
            Storage.setSoundEnabled(this, enabled)
            if (enabled) {
                SoundManager.playCorrect(this)
            }
        }

        // Сброс прогресса с подтверждением
        btnReset.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle(Strings.t(this, "reset_q"))
                .setMessage(Strings.t(this, "reset_msg"))
                .setPositiveButton(Strings.t(this, "yes")) { _, _ ->
                    Storage.resetProgress(this, login)
                    updateStats()
                    Toast.makeText(this, Strings.t(this, "progress_reset"), Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton(Strings.t(this, "no"), null)
                .show()
        }

        // Выход из профиля
        btnLogout.setOnClickListener {
            Storage.logout(this)
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }

    // Обновить уровень и XP
    private fun updateStats() {
        val xp = Storage.getTotalXp(this, login)
        val level = xp / 100 + 1
        tvLevel.text = "${Strings.t(this, "level")}$level"
        tvXp.text = "${Strings.t(this, "xp_label")}$xp"
        tvGems.text = "${Strings.t(this, "gems")}${CourseStore.getGems(this, login)}"
        tvStreak.text = "${Strings.t(this, "streak")}${CourseStore.getStreak(this, login)}"
    }

    // Управление курсами
    private fun updateCourseManagement() {
        val container = findViewById<LinearLayout>(R.id.layoutCourseManagement)
            ?: return
        container.removeAllViews()

        val enrolled = CourseStore.getEnrolled(this, login)
        if (enrolled.isEmpty()) return

        for (uc in enrolled) {
            val course = CourseCatalog.find(uc.courseId) ?: continue
            val row = LinearLayout(this)
            row.orientation = LinearLayout.HORIZONTAL
            row.gravity = Gravity.CENTER_VERTICAL
            val rowLp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            rowLp.bottomMargin = (8 * resources.displayMetrics.density).toInt()
            row.layoutParams = rowLp

            val tvFlag = TextView(this)
            tvFlag.text = "${course.flag} ${course.targetName}"
            tvFlag.textSize = 16f
            tvFlag.setTextColor(ContextCompat.getColor(this, R.color.text_main))
            val tvLp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            tvFlag.layoutParams = tvLp

            val btnDel = Button(this)
            btnDel.text = Strings.t(this, "delete")
            btnDel.textSize = 12f
            btnDel.setTextColor(ContextCompat.getColor(this, R.color.on_accent))
            val btnLp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            btnDel.layoutParams = btnLp

            btnDel.setOnClickListener {
                val allEnrolled = CourseStore.getEnrolled(this, login)
                if (allEnrolled.size <= 1) {
                    Toast.makeText(this, Strings.t(this, "cannot_delete_last"), Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                AlertDialog.Builder(this)
                    .setTitle(Strings.t(this, "delete_course_q"))
                    .setMessage("${course.flag} ${course.targetName}\n${Strings.t(this, "delete_course_msg")}")
                    .setPositiveButton(Strings.t(this, "delete")) { _, _ ->
                        val success = CourseApi.deleteCourse(this, login, uc.id)
                        if (!success) {
                            Toast.makeText(this, Strings.t(this, "cannot_delete_last"), Toast.LENGTH_SHORT).show()
                            return@setPositiveButton
                        }
                        updateCourseManagement()
                        Toast.makeText(this, Strings.t(this, "progress_reset"), Toast.LENGTH_SHORT).show()
                    }
                    .setNegativeButton(Strings.t(this, "no"), null)
                    .show()
            }

            row.addView(tvFlag)
            row.addView(btnDel)
            container.addView(row)
        }
    }
}
