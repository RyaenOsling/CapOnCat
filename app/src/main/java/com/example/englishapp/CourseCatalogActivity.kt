package com.example.englishapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

// ─────────────────────────────────────────────
//  Адаптер для списка курсов
// ─────────────────────────────────────────────
class CourseAdapter(
    private val context: Context,
    private val items: List<Course>,
    private val enrolledIds: Set<String>,   // courseId уже добавленных курсов
    private val onCourseClick: (Course) -> Unit
) : RecyclerView.Adapter<CourseAdapter.VH>() {

    inner class VH(v: View) : RecyclerView.ViewHolder(v) {
        val flag: TextView = v.findViewById(R.id.tvCourseFlag)
        val name: TextView = v.findViewById(R.id.tvCourseName)
        val desc: TextView = v.findViewById(R.id.tvCourseDesc)
        val status: TextView = v.findViewById(R.id.tvCourseStatus)
        val card: View = v.findViewById(R.id.cardCourse)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(context).inflate(R.layout.item_course, parent, false)
        return VH(v)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(h: VH, pos: Int) {
        val course = items[pos]
        val appLang = Storage.getLang(context)
        h.flag.text = course.flag
        h.name.text = course.targetName
        val sourceLangName = when (course.sourceLangCode) {
            "ru" -> if (appLang == "en") "Russian" else "русском"
            "es" -> if (appLang == "en") "Spanish" else "испанском"
            "de" -> if (appLang == "en") "German" else "немецком"
            else -> if (appLang == "en") "English" else "английском"
        }
        h.desc.text = if (appLang == "en")
            "Learn ${course.targetName} (taught in $sourceLangName)"
        else
            "Учить ${course.targetName} (курс на $sourceLangName)"

        val enrolled = course.id in enrolledIds
        h.status.text = if (enrolled) "✓" else "+"
        h.status.setTextColor(
            if (enrolled) 0xFF1E8449.toInt() else 0xFF5F6368.toInt()
        )

        h.card.setOnClickListener { onCourseClick(course) }
    }
}

// ─────────────────────────────────────────────
//  Экран каталога курсов
// ─────────────────────────────────────────────
class CourseCatalogActivity : AppCompatActivity() {

    private lateinit var login: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_course_catalog)

        login = Storage.getCurrent(this)

        // Закрыть каталог
        findViewById<TextView>(R.id.btnCatalogClose).setOnClickListener { finish() }

        // Заголовок на нужном языке
        val appLang = Storage.getLang(this)
        findViewById<TextView>(R.id.tvCatalogTitle).text = Strings.t(this, "add_course_title")
        findViewById<TextView>(R.id.tvMyCourses).text = Strings.t(this, "my_courses")
        findViewById<TextView>(R.id.tvMainSection).text = Strings.t(this, "start_learning")
        findViewById<TextView>(R.id.btnMoreCourses).text = Strings.t(this, "more_courses")

        loadCourses()

        // Спойлер «Больше курсов»
        val rvOther = findViewById<RecyclerView>(R.id.rvOther)
        val btnMore = findViewById<TextView>(R.id.btnMoreCourses)
        btnMore.setOnClickListener {
            if (rvOther.visibility == View.GONE) {
                rvOther.visibility = View.VISIBLE
                btnMore.text = if (appLang == "en") "▾ More courses" else "▾ Больше курсов"
            } else {
                rvOther.visibility = View.GONE
                btnMore.text = Strings.t(this, "more_courses")
            }
        }
    }

    private fun loadCourses() {
        val appLang = Storage.getLang(this)
        val response = CourseApi.getCourses(this, login)
        val enrolled = response.enrolled
        val enrolledIds = enrolled.map { it.courseId }.toSet()

        val mainCourses = CourseCatalog.forSourceLang(appLang)
        val otherCourses = CourseCatalog.otherSourceLang(appLang)

        // Enrolled section
        val rvEnrolled = findViewById<RecyclerView>(R.id.rvEnrolled)
        val tvMyCourses = findViewById<TextView>(R.id.tvMyCourses)
        val divider = findViewById<View>(R.id.dividerEnrolled)

        if (enrolled.isNotEmpty()) {
            tvMyCourses.visibility = View.VISIBLE
            rvEnrolled.visibility = View.VISIBLE
            divider.visibility = View.VISIBLE

            val enrolledCourses = enrolled.mapNotNull { uc -> CourseCatalog.find(uc.courseId) }
            rvEnrolled.layoutManager = LinearLayoutManager(this)
            rvEnrolled.adapter = CourseAdapter(this, enrolledCourses, enrolledIds) { course ->
                switchToCourse(course.id)
            }
        }

        // Main section
        val rvMain = findViewById<RecyclerView>(R.id.rvMain)
        rvMain.layoutManager = LinearLayoutManager(this)
        rvMain.adapter = CourseAdapter(this, mainCourses, enrolledIds) { course ->
            onCourseSelected(course)
        }

        // Other section
        val rvOther = findViewById<RecyclerView>(R.id.rvOther)
        rvOther.layoutManager = LinearLayoutManager(this)
        rvOther.adapter = CourseAdapter(this, otherCourses, enrolledIds) { course ->
            onCourseSelectedOtherLang(course)
        }

        // Скрыть «Больше курсов», если пусто
        if (otherCourses.isEmpty()) {
            findViewById<TextView>(R.id.btnMoreCourses).visibility = View.GONE
        }
    }

    // Курс с другим языком интерфейса — показываем предупреждение
    private fun onCourseSelectedOtherLang(course: Course) {
        val appLang = Storage.getLang(this)
        val sourceLangName = when (course.sourceLangCode) {
            "ru" -> if (appLang == "en") "Russian" else "русском"
            "es" -> if (appLang == "en") "Spanish" else "испанском"
            "de" -> if (appLang == "en") "German" else "немецком"
            else -> if (appLang == "en") "English" else "английском"
        }
        val msg = if (appLang == "en")
            "This course is taught in $sourceLangName. The app interface will adapt to that language."
        else
            "Этот курс преподаётся на $sourceLangName языке. Интерфейс приложения адаптируется."

        AlertDialog.Builder(this)
            .setTitle(Strings.t(this, "lang_switch_title"))
            .setMessage(msg)
            .setPositiveButton(Strings.t(this, "continue_btn")) { _, _ ->
                onCourseSelected(course)
            }
            .setNegativeButton(Strings.t(this, "no"), null)
            .show()
    }

    // Выбор курса: если уже enrolled — переключить, иначе — онбординг
    private fun onCourseSelected(course: Course) {
        val existing = CourseStore.findEnrolled(this, login, course.id)
        if (existing != null) {
            switchToCourse(course.id)
            return
        }
        // Онбординг: выбор между стартом с нуля и Placement Test
        AlertDialog.Builder(this)
            .setTitle(course.flag + " " + course.targetName)
            .setMessage(Strings.t(this, "how_to_start"))
            .setPositiveButton(Strings.t(this, "from_beginning")) { _, _ ->
                enrollAndStart(course, lessonId = 1)
            }
            .setNeutralButton(Strings.t(this, "placement_test")) { _, _ ->
                startPlacementTest(course)
            }
            .setNegativeButton(Strings.t(this, "no"), null)
            .show()
    }

    private fun enrollAndStart(course: Course, lessonId: Int) {
        val uc = CourseApi.enrollCourse(this, login, course.id)
        CourseStore.setLesson(this, uc.id, lessonId)
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        startActivity(intent)
        finish()
    }

    private fun startPlacementTest(course: Course) {
        val intent = Intent(this, PlacementTestActivity::class.java)
        intent.putExtra("course_id", course.id)
        startActivity(intent)
    }

    private fun switchToCourse(courseId: String) {
        val uc = CourseStore.findEnrolled(this, login, courseId) ?: return
        CourseApi.setActiveCourse(this, login, uc.id)
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        startActivity(intent)
        finish()
    }
}
