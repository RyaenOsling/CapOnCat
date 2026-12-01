package com.example.englishapp

import android.content.Context
import com.example.englishapp.database.AppDatabase

// ─────────────────────────────────────────────
//  Модели данных
// ─────────────────────────────────────────────

/** Справочник доступных языковых пар (Courses) */
data class Course(
    val id: String,             // "ru_en", "ru_es", "ru_de", "en_ja", "en_es", "en_de", "en_ru", "es_ru"
    val sourceLangCode: String,   // язык обучения и интерфейса: "ru", "en", "es"
    val targetLangCode: String,   // изучаемый язык: "en", "es", "de", "ja", "ru"
    val targetName: String,     // отображаемое название изучаемого языка
    val flag: String,           // эмодзи-флаг
    val isPublished: Boolean = true
)

/** Подписка пользователя на курс (User_Courses) */
data class UserCourse(
    val id: Int,                // уникальный ID подписки (авто-инкремент)
    val userId: String,         // логин пользователя (user_id)
    val courseId: String,       // ID курса (course_id)
    val xp: Int = 0,            // опыт в этом курсе
    val currentLessonId: Int = 1// точка на карте прогресса (current_lesson_id)
)

// ─────────────────────────────────────────────
//  Каталог курсов (статичный справочник)
// ─────────────────────────────────────────────

object CourseCatalog {

    val all: List<Course> = listOf(
        Course("ru_en", "ru", "en", "English",  "🇬🇧"),
        Course("ru_es", "ru", "es", "Español",  "🇪🇸"),
        Course("ru_de", "ru", "de", "Deutsch",  "🇩🇪"),
        Course("en_ja", "en", "ja", "Japanese", "🇯🇵"),
        Course("en_es", "en", "es", "Español",  "🇪🇸"),
        Course("en_de", "en", "de", "Deutsch",  "🇩🇪"),
        Course("en_ru", "en", "ru", "Russian",  "🇷🇺"),
        Course("es_ru", "es", "ru", "Russian",  "🇷🇺")
    )

    fun find(courseId: String): Course? = all.firstOrNull { it.id == courseId }

    /** Курсы, подходящие для текущего языка интерфейса */
    fun forSourceLang(sourceLang: String): List<Course> =
        all.filter { it.isPublished && it.sourceLangCode == sourceLang }

    /** Курсы на другом языке обучения (нужно предупреждение) */
    fun otherSourceLang(sourceLang: String): List<Course> =
        all.filter { it.isPublished && it.sourceLangCode != sourceLang }
}

// ─────────────────────────────────────────────
//  CourseStore — персистентность UserCourse и глобального профиля (через SQLite AppDatabase)
// ─────────────────────────────────────────────

object CourseStore {

    private fun dao(context: Context) = AppDatabase.getInstance(context).userCourseDao

    // ── Публичное API ─────────────────────────

    /** Все подписки пользователя */
    fun getEnrolled(context: Context, login: String): List<UserCourse> =
        dao(context).getEnrolled(login)

    /** Найти подписку по courseId */
    fun findEnrolled(context: Context, login: String, courseId: String): UserCourse? =
        dao(context).findEnrolled(login, courseId)

    /** Подписать пользователя на курс; если уже подписан — вернуть существующую */
    fun enroll(context: Context, login: String, courseId: String): UserCourse =
        dao(context).enroll(login, courseId)

    /** ID активной UserCourse */
    fun getActiveUcId(context: Context, login: String): Int =
        dao(context).getActiveUcId(login)

    /** Установить активную UserCourse (active_user_course_id) */
    fun setActiveUcId(context: Context, login: String, ucId: Int) {
        dao(context).setActiveUcId(login, ucId)
    }

    /** Активная UserCourse пользователя */
    fun getActiveCourse(context: Context, login: String): UserCourse? =
        dao(context).getActiveCourse(login)

    /** Добавить XP в конкретную UserCourse */
    fun addXp(context: Context, ucId: Int, amount: Int) {
        dao(context).addCourseXp(ucId, amount)
    }

    /** Обновить currentLessonId */
    fun setLesson(context: Context, ucId: Int, lessonId: Int) {
        dao(context).setLesson(ucId, lessonId)
    }

    /**
     * Удалить подписку (сбросить прогресс по ней).
     * Важно: Запрещает удалять единственный активный курс!
     * @return true если удалено, false если курс был единственным
     */
    fun unenroll(context: Context, login: String, ucId: Int): Boolean =
        dao(context).unenroll(login, ucId)

    // ── Gems / Streak ─────────────────────────

    fun getGems(context: Context, login: String): Int =
        dao(context).getGems(login)

    fun addGems(context: Context, login: String, amount: Int) {
        dao(context).addGems(login, amount)
    }

    fun getStreak(context: Context, login: String): Int =
        dao(context).getStreak(login)

    fun incrementStreak(context: Context, login: String) {
        dao(context).incrementStreak(login)
    }

    // ── Хелперы ───────────────────────────────

    fun activeCourseDisplayName(context: Context, login: String): String {
        val uc = getActiveCourse(context, login) ?: return ""
        return CourseCatalog.find(uc.courseId)?.targetName ?: uc.courseId
    }

    fun activeCourseFlag(context: Context, login: String): String {
        val uc = getActiveCourse(context, login) ?: return "🌐"
        return CourseCatalog.find(uc.courseId)?.flag ?: "🌐"
    }
}

// ─────────────────────────────────────────────
//  CourseApi / CourseRepository — интерфейс методов доступа (API mapping)
//  Реализует требования пункта 4:
//    GET    /api/v1/courses
//    POST   /api/v1/user/courses
//    PATCH  /api/v1/user/active-course
//    DELETE /api/v1/user/courses/:id
// ─────────────────────────────────────────────

object CourseApi {

    data class CoursesResponse(
        val courses: List<Course>,
        val enrolled: List<UserCourse>
    )

    /** GET /api/v1/courses — список всех курсов и зачисленных подписок */
    fun getCourses(context: Context, login: String): CoursesResponse {
        return CoursesResponse(
            courses = CourseCatalog.all,
            enrolled = CourseStore.getEnrolled(context, login)
        )
    }

    /** POST /api/v1/user/courses — добавление нового курса */
    fun enrollCourse(context: Context, login: String, courseId: String): UserCourse {
        val uc = CourseStore.enroll(context, login, courseId)
        CourseStore.setActiveUcId(context, login, uc.id)
        // Язык приложения НЕ сбрасывается при смене/выборе курса — сохраняется выбор пользователя
        return uc
    }

    /** PATCH /api/v1/user/active-course — изменение активного курса */
    fun setActiveCourse(context: Context, login: String, userCourseId: Int): Boolean {
        val enrolled = CourseStore.getEnrolled(context, login)
        val target = enrolled.firstOrNull { it.id == userCourseId } ?: return false
        CourseStore.setActiveUcId(context, login, userCourseId)
        // Язык приложения НЕ сбрасывается при переключении курса — сохраняется выбор пользователя
        return true
    }

    /** DELETE /api/v1/user/courses/:id — удаление курса */
    fun deleteCourse(context: Context, login: String, userCourseId: Int): Boolean {
        return CourseStore.unenroll(context, login, userCourseId)
    }
}
