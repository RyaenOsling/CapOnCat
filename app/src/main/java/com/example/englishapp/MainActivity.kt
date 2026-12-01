package com.example.englishapp

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.NestedScrollView

class MainActivity : AppCompatActivity() {

    private lateinit var tvTopFlag: TextView
    private lateinit var tvTopCourseNum: TextView
    private lateinit var tvStreakCount: TextView
    private lateinit var tvGemsCount: TextView
    private lateinit var badgeQuestIndicator: View
    private lateinit var btnQuestsTop: View
    private lateinit var btnCoursePicker: View
    private lateinit var btnStreak: View
    private lateinit var btnGems: View

    private lateinit var unitHeaderBanner: View
    private lateinit var tvUnitSubtitle: TextView
    private lateinit var tvUnitTitle: TextView
    private lateinit var btnGuidebook: TextView

    private lateinit var scrollLevels: NestedScrollView
    private lateinit var layoutLevelsPath: LinearLayout
    private lateinit var btnScrollToCurrent: TextView

    private var activeNodeRowView: View? = null
    private var module2BannerView: View? = null

    // Модель типа кнопки
    enum class NodeType {
        GOLD_STAR,      // Золотая 3D звезда (стартовая)
        GREEN_STAR,     // Зелёная 3D звезда (урок Модуля 1)
        HEADPHONES,     // Наушники (аудио-задание)
        BLUE_STAR,      // Синяя 3D звезда (урок Модуля 2)
        BLUE_HEADPHONES,// Синие 3D наушники (урок 2 Модуля 2)
        MICROPHONE,     // Микрофон (разговорный тест)
        CHEST,          // Сундук с сокровищами
        TROPHY          // Финал / Трофей раздела
    }

    data class PathNode(
        val moduleId: Int,           // 1 или 2
        val stepIndex: Int,          // Уникальный индекс
        val type: NodeType,
        val lessonId: Int,           // Номер урока в WordBank (1..5)
        val titleRu: String,
        val titleEn: String,
        val iconText: String,
        val offsetXdp: Int           // Смещение для дорожки-змейки
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Верхняя панель ресурсов
        tvTopFlag = findViewById(R.id.tvTopFlag)
        tvTopCourseNum = findViewById(R.id.tvTopCourseNum)
        tvStreakCount = findViewById(R.id.tvStreakCount)
        tvGemsCount = findViewById(R.id.tvGemsCount)
        badgeQuestIndicator = findViewById(R.id.badgeQuestIndicator)
        btnQuestsTop = findViewById(R.id.btnQuestsTop)
        btnCoursePicker = findViewById(R.id.btnCoursePicker)
        btnStreak = findViewById(R.id.btnStreak)
        btnGems = findViewById(R.id.btnGems)

        // Главная плашка
        unitHeaderBanner = findViewById(R.id.unitHeaderBanner)
        tvUnitSubtitle = findViewById(R.id.tvUnitSubtitle)
        tvUnitTitle = findViewById(R.id.tvUnitTitle)
        btnGuidebook = findViewById(R.id.btnGuidebook)

        // Скролл и дорожка
        scrollLevels = findViewById(R.id.scrollLevels)
        layoutLevelsPath = findViewById(R.id.layoutLevelsPath)
        btnScrollToCurrent = findViewById(R.id.btnScrollToCurrent)

        // Навигация
        Nav.setup(this)

        btnCoursePicker.setOnClickListener {
            startActivity(Intent(this, CourseCatalogActivity::class.java))
        }

        btnQuestsTop.setOnClickListener {
            QuestsDialog.show(this) { onResume() }
        }

        btnStreak.setOnClickListener {
            val login = Storage.getCurrent(this)
            val streak = CourseStore.getStreak(this, login)
            val msg = Strings.t(this, "streak_toast", streak)
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }

        btnGems.setOnClickListener {
            val login = Storage.getCurrent(this)
            val gems = CourseStore.getGems(this, login)
            val msg = Strings.t(this, "gems_toast", gems)
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }

        btnScrollToCurrent.setOnClickListener {
            activeNodeRowView?.let { nodeView ->
                scrollLevels.smoothScrollTo(0, nodeView.top - 80)
            } ?: module2BannerView?.let { m2View ->
                scrollLevels.smoothScrollTo(0, m2View.top - 40)
            }
        }
    }

    override fun onResume() {
        super.onResume()

        val login = Storage.getCurrent(this)
        if (login.isEmpty()) {
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            return
        }

        updateTopBar(login)
        renderModulesAndPaths(login)
        Nav.setup(this)
    }

    private fun updateTopBar(login: String) {
        val uc = CourseStore.getActiveCourse(this, login)
        val course = uc?.let { CourseCatalog.find(it.courseId) }

        tvTopFlag.text = course?.flag ?: "🌐"
        val currentLesson = uc?.currentLessonId ?: 1
        val currentModule = if (currentLesson >= 5) 2 else 1
        tvTopCourseNum.text = " M$currentModule"

        tvStreakCount.text = CourseStore.getStreak(this, login).toString()
        tvGemsCount.text = CourseStore.getGems(this, login).toString()

        val hasQuests = QuestStore.hasUnclaimedQuests(this, login)
        badgeQuestIndicator.visibility = if (hasQuests) View.VISIBLE else View.GONE
        findViewById<TextView>(R.id.tvCatEncouragement)?.text = Strings.t(this, "cat_encouragement")
    }

    // ─────────────────────────────────────────
    //  Рендеринг Модулей 1 и 2, разделов и путей
    // ─────────────────────────────────────────
    private fun renderModulesAndPaths(login: String) {
        layoutLevelsPath.removeAllViews()
        activeNodeRowView = null
        module2BannerView = null

        val uc = CourseStore.getActiveCourse(this, login) ?: return
        val currentLesson = uc.currentLessonId
        val courseId = uc.courseId
        val density = resources.displayMetrics.density

        // Настройка первой плашки (Модуль 1)
        val curLessonInfo = WordBank.getLesson(courseId, 1)
        tvUnitSubtitle.text = Strings.t(this, "module_1_sub")
        tvUnitTitle.text = Strings.t(this, "module_1_title")
        btnGuidebook.setOnClickListener {
            GuidebookDialog.show(this, courseId, 1)
        }

        // ── 1. Узлы Модуля 1 (Зелёный цвет) ──
        val module1Nodes = listOf(
            PathNode(1, 1, NodeType.GOLD_STAR,  1, "Приветствия и основы", "Greetings & Basics", "⭐", +25),
            PathNode(1, 2, NodeType.GREEN_STAR, 2, "Еда и напитки",       "Food & Drinks",       "⭐", -35),
            PathNode(1, 3, NodeType.HEADPHONES, 3, "Задание на слух",     "Listening Practice",  "🎧", -75),
            PathNode(1, 4, NodeType.CHEST,      3, "Сундук Модуля 1",     "Module 1 Chest",      "🎁", +45),
            PathNode(1, 5, NodeType.TROPHY,     3, "Финал Модуля 1",      "Module 1 Trophy",     "🏆",   0)
        )

        renderModuleSection(1, module1Nodes, currentLesson, login, uc, density)

        // ── 2. Разделитель и Плашка Модуля 2 (Синий цвет) ──
        val m2Banner = createModule2Banner(density, courseId)
        module2BannerView = m2Banner
        layoutLevelsPath.addView(m2Banner)

        // ── 3. Узлы Модуля 2 (Синий цвет) ──
        // Кнопка 1 (Урок 4): "Город и природа" (с заданиями!)
        // Кнопка 2 (Урок 5): "Действия и время" (с заданиями!)
        val module2Nodes = listOf(
            PathNode(2, 6,  NodeType.BLUE_STAR,       4, "Город и природа",    "Nature & City",       "⭐", -30),
            PathNode(2, 7,  NodeType.BLUE_HEADPHONES, 5, "Действия и время",   "Actions & Time",      "🎧", -70),
            PathNode(2, 8,  NodeType.MICROPHONE,      4, "Разговорная практика","Speaking Review",     "🎤", +20),
            PathNode(2, 9,  NodeType.CHEST,           5, "Сундук Модуля 2",    "Module 2 Chest",      "🎁", +60),
            PathNode(2, 10, NodeType.TROPHY,          5, "Финал Модуля 2",     "Module 2 Trophy",     "🏆",   0)
        )

        renderModuleSection(2, module2Nodes, currentLesson, login, uc, density)

        // ── 4. Перемещение ко 2 модулю, если пользователь прошёл 1 кнопку 2-го модуля! ──
        // 1-я кнопка Модуля 2 — это урок 4. Если currentLesson >= 5, она уже пройдена!
        if (currentLesson >= 5) {
            scrollLevels.post {
                val targetY = module2BannerView?.top ?: 0
                scrollLevels.smoothScrollTo(0, targetY - (20 * density).toInt())
            }
        }
    }

    // Создание плашки Модуля 2
    private fun createModule2Banner(density: Float, courseId: String): View {
        val banner = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            val padH = (16 * density).toInt()
            val padV = (14 * density).toInt()
            setPadding(padH, padV, padH, padV)
            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.bg_unit2_banner)
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            lp.marginEnd = (16 * density).toInt()
            lp.marginStart = (16 * density).toInt()
            lp.topMargin = (24 * density).toInt()
            lp.bottomMargin = (20 * density).toInt()
            layoutParams = lp
        }

        val textLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val tvSub = TextView(this).apply {
            text = Strings.t(this@MainActivity, "module_2_sub")
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#E0F2FE"))
        }

        val tvTitle = TextView(this).apply {
            text = Strings.t(this@MainActivity, "module_2_title")
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            setPadding(0, (2 * density).toInt(), 0, 0)
        }

        textLayout.addView(tvSub)
        textLayout.addView(tvTitle)

        val btnGuide = TextView(this).apply {
            text = "📖"
            textSize = 22f
            gravity = android.view.Gravity.CENTER
            val size = (44 * density).toInt()
            layoutParams = LinearLayout.LayoutParams(size, size)
            setOnClickListener {
                GuidebookDialog.show(this@MainActivity, courseId, 4)
            }
        }

        banner.addView(textLayout)
        banner.addView(btnGuide)
        return banner
    }

    // Рендеринг узлов и соединительных путей для модуля
    private fun renderModuleSection(
        moduleId: Int,
        nodes: List<PathNode>,
        currentLesson: Int,
        login: String,
        uc: UserCourse,
        density: Float
    ) {
        for (i in nodes.indices) {
            val node = nodes[i]

            // Определение состояния узла
            val isCompleted = when {
                moduleId == 1 && node.lessonId < currentLesson -> true
                moduleId == 1 && currentLesson >= 4 -> true
                moduleId == 2 && node.lessonId < currentLesson -> true
                else -> false
            }

            val isCurrent = when {
                moduleId == 1 && currentLesson <= 3 && node.lessonId == currentLesson -> true
                moduleId == 2 && currentLesson == node.lessonId -> true
                else -> false
            }

            val isLocked = when {
                moduleId == 2 && currentLesson < 4 -> true // Модуль 2 заблокирован пока не пройден Модуль 1
                node.lessonId > currentLesson -> true
                else -> false
            }

            // Ряд для кнопки уровня
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER
                val lp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                layoutParams = lp
            }

            val nodeContainer = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = android.view.Gravity.CENTER
                translationX = node.offsetXdp * density
            }

            val btnNode = TextView(this).apply {
                textSize = 30f
                gravity = android.view.Gravity.CENTER
                typeface = Typeface.DEFAULT_BOLD

                when (node.type) {
                    NodeType.GOLD_STAR -> {
                        val size = (72 * density).toInt()
                        layoutParams = LinearLayout.LayoutParams(size, size)
                        background = ContextCompat.getDrawable(this@MainActivity, R.drawable.btn_duo_yellow_3d)
                        text = "⭐"
                    }
                    NodeType.GREEN_STAR -> {
                        val size = (68 * density).toInt()
                        layoutParams = LinearLayout.LayoutParams(size, size)
                        if (isLocked) {
                            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.btn_duo_gray_3d)
                            text = "🔒"
                        } else {
                            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.btn_duo_green_3d)
                            text = "⭐"
                        }
                    }
                    NodeType.HEADPHONES -> {
                        val size = (68 * density).toInt()
                        layoutParams = LinearLayout.LayoutParams(size, size)
                        if (isLocked) {
                            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.btn_duo_gray_3d)
                            text = "🔒"
                        } else {
                            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.btn_duo_green_3d)
                            text = "🎧"
                        }
                    }
                    NodeType.BLUE_STAR -> {
                        val size = (68 * density).toInt()
                        layoutParams = LinearLayout.LayoutParams(size, size)
                        if (isLocked) {
                            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.btn_duo_gray_3d)
                            text = "🔒"
                        } else {
                            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.btn_duo_blue_node)
                            text = "⭐"
                        }
                    }
                    NodeType.BLUE_HEADPHONES -> {
                        val size = (68 * density).toInt()
                        layoutParams = LinearLayout.LayoutParams(size, size)
                        if (isLocked) {
                            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.btn_duo_gray_3d)
                            text = "🔒"
                        } else {
                            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.btn_duo_blue_node)
                            text = "🎧"
                        }
                    }
                    NodeType.MICROPHONE -> {
                        val size = (68 * density).toInt()
                        layoutParams = LinearLayout.LayoutParams(size, size)
                        if (isLocked) {
                            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.btn_duo_gray_3d)
                            text = "🔒"
                        } else {
                            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.btn_duo_blue_node)
                            text = "🎤"
                        }
                    }
                    NodeType.CHEST -> {
                        val size = (64 * density).toInt()
                        layoutParams = LinearLayout.LayoutParams(size, size)
                        val isOpened = QuestStore.isChestOpened(this@MainActivity, login, node.stepIndex)
                        if (isOpened) {
                            text = "📦"
                            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.btn_duo_gray_3d)
                        } else {
                            text = "🎁"
                            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.btn_duo_yellow_3d)
                        }
                    }
                    NodeType.TROPHY -> {
                        val size = (76 * density).toInt()
                        layoutParams = LinearLayout.LayoutParams(size, size)
                        if (isLocked) {
                            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.btn_duo_gray_3d)
                            text = "🔒"
                        } else {
                            background = if (moduleId == 1) {
                                ContextCompat.getDrawable(this@MainActivity, R.drawable.btn_duo_green_3d)
                            } else {
                                ContextCompat.getDrawable(this@MainActivity, R.drawable.btn_duo_blue_node)
                            }
                            text = "🏆"
                        }
                    }
                }

                setOnClickListener {
                    onNodeClick(node, uc, login, isLocked)
                }
            }

            nodeContainer.addView(btnNode)
            row.addView(nodeContainer)

            if (isCurrent && activeNodeRowView == null) {
                activeNodeRowView = row
            }

            layoutLevelsPath.addView(row)

            // ── Добавляем путь (соединительные точки) к следующему узлу ──
            if (i < nodes.size - 1) {
                val nextNode = nodes[i + 1]
                val pathView = createConnectingPathView(
                    node.offsetXdp,
                    nextNode.offsetXdp,
                    isCompleted,
                    moduleId,
                    density
                )
                layoutLevelsPath.addView(pathView)
            }
        }
    }

    // ─────────────────────────────────────────
    //  Создание видимого пути между кнопками (добавь пути)
    // ─────────────────────────────────────────
    private fun createConnectingPathView(
        fromXdp: Int,
        toXdp: Int,
        isCompleted: Boolean,
        moduleId: Int,
        density: Float
    ): View {
        val pathLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = android.view.Gravity.CENTER
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                (42 * density).toInt()
            )
            layoutParams = lp
        }

        // Выбираем цвет точки пути
        val dotDrawableRes = when {
            !isCompleted -> R.drawable.bg_path_dot_gray
            moduleId == 1 -> R.drawable.bg_path_dot_green
            else -> R.drawable.bg_path_dot_blue
        }

        // 3 точки, интерполирующие смещение от fromXdp до toXdp
        val fractions = listOf(0.25f, 0.50f, 0.75f)
        for (f in fractions) {
            val interX = fromXdp + (toXdp - fromXdp) * f
            val dot = View(this).apply {
                val size = (10 * density).toInt()
                val lp = LinearLayout.LayoutParams(size, size)
                lp.bottomMargin = (3 * density).toInt()
                layoutParams = lp
                background = ContextCompat.getDrawable(this@MainActivity, dotDrawableRes)
                translationX = interX * density
            }
            pathLayout.addView(dot)
        }

        return pathLayout
    }

    private fun onNodeClick(node: PathNode, uc: UserCourse, login: String, isLocked: Boolean) {
        if (isLocked) {
            Toast.makeText(this, Strings.t(this, "unlock_prev_first"), Toast.LENGTH_SHORT).show()
            return
        }

        if (node.type == NodeType.CHEST) {
            handleChestClick(node, login)
            return
        }

        showLevelStartDialog(node, uc)
    }

    private fun handleChestClick(node: PathNode, login: String) {
        val chestId = node.stepIndex
        if (QuestStore.isChestOpened(this, login, chestId)) {
            Toast.makeText(this, Strings.t(this, "chest_opened_already"), Toast.LENGTH_SHORT).show()
            return
        }

        val reward = if (node.moduleId == 2) 30 else 25
        QuestStore.openChest(this, login, chestId, reward)
        SoundManager.playChest(this)

        AlertDialog.Builder(this)
            .setTitle(Strings.t(this, "chest_title"))
            .setMessage(String.format(Strings.t(this, "chest_reward"), reward))
            .setPositiveButton(Strings.t(this, "great_btn"), null)
            .show()

        onResume()
    }

    private fun showLevelStartDialog(node: PathNode, uc: UserCourse) {
        val appLang = Storage.getLang(this)
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_level_node, null)
        val dialog = AlertDialog.Builder(this)
            .setView(view)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val tvIcon = view.findViewById<TextView>(R.id.tvNodeIcon)
        val tvTitle = view.findViewById<TextView>(R.id.tvNodeTitle)
        val tvSub = view.findViewById<TextView>(R.id.tvNodeSubtitle)
        val btnStart = view.findViewById<Button>(R.id.btnStartNodeLesson)

        tvIcon.text = node.iconText
        if (node.moduleId == 2) {
            tvIcon.background = ContextCompat.getDrawable(this, R.drawable.btn_duo_blue_node)
        }

        tvTitle.text = if (appLang == "en") node.titleEn else node.titleRu

        tvSub.text = when (node.type) {
            NodeType.HEADPHONES, NodeType.BLUE_HEADPHONES -> Strings.t(this, "listening_exercise")
            NodeType.MICROPHONE -> Strings.t(this, "speaking_exercise")
            NodeType.TROPHY -> Strings.t(this, "unit_trophy")
            else -> Strings.t(this, "module_lesson_format", node.moduleId, node.lessonId)
        }

        val isPractice = node.lessonId < uc.currentLessonId
        btnStart.text = if (isPractice) Strings.t(this, "lesson_practice") else Strings.t(this, "lesson_start")

        if (node.moduleId == 2) {
            btnStart.background = ContextCompat.getDrawable(this, R.drawable.btn_duo_blue_3d)
        }

        btnStart.setOnClickListener {
            dialog.dismiss()
            val intent = Intent(this, GameActivity::class.java)
            intent.putExtra("course_id", uc.courseId)
            intent.putExtra("lesson_id", node.lessonId)
            startActivity(intent)
        }

        dialog.show()
    }

    fun refreshUi() {
        onResume()
    }
}
