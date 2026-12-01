package com.example.englishapp

import android.content.Context

/**
 * Информация о конкретном уроке курса.
 */
data class LessonInfo(
    val lessonId: Int,                       // Номер урока (1, 2, 3, 4, 5...)
    val titleRu: String,                     // Название на русском
    val titleEn: String,                     // Название на английском
    val words: List<Pair<String, String>>    // Список слов: (слово на изучаемом языке, перевод)
) {
    fun title(context: Context): String = if (Storage.getLang(context) == "en") titleEn else titleRu
}

// Разделение уроков по курсам и языкам.
object WordBank {

    // ── 1. ru_en: Английский для русскоязычных ────────────────
    private val ruEnLessons = listOf(
        LessonInfo(1, "Приветствия и основы", "Greetings & Basics", listOf(
            Pair("hello", "привет"), Pair("cat", "кот"), Pair("dog", "собака"),
            Pair("house", "дом"), Pair("water", "вода")
        )),
        LessonInfo(2, "Еда и напитки", "Food & Drinks", listOf(
            Pair("apple", "яблоко"), Pair("bread", "хлеб"), Pair("milk", "молоко"),
            Pair("tea", "чай"), Pair("coffee", "кофе")
        )),
        LessonInfo(3, "Семья и люди", "Family & People", listOf(
            Pair("mother", "мама"), Pair("father", "папа"), Pair("friend", "друг"),
            Pair("family", "семья"), Pair("boy", "мальчик")
        )),
        LessonInfo(4, "Природа и город", "Nature & City", listOf(
            Pair("sun", "солнце"), Pair("sky", "небо"), Pair("tree", "дерево"),
            Pair("fish", "рыба"), Pair("city", "город")
        )),
        LessonInfo(5, "Действия и время", "Actions & Time", listOf(
            Pair("read", "читать"), Pair("write", "писать"), Pair("run", "бежать"),
            Pair("day", "день"), Pair("night", "ночь")
        ))
    )

    // ── 2. ru_es: Испанский для русскоязычных ────────────────
    private val ruEsLessons = listOf(
        LessonInfo(1, "Приветствия и основы", "Greetings & Basics", listOf(
            Pair("hola", "привет"), Pair("gato", "кот"), Pair("perro", "собака"),
            Pair("casa", "дом"), Pair("agua", "вода")
        )),
        LessonInfo(2, "Еда и напитки", "Food & Drinks", listOf(
            Pair("manzana", "яблоко"), Pair("pan", "хлеб"), Pair("leche", "молоко"),
            Pair("café", "кофе"), Pair("té", "чай")
        )),
        LessonInfo(3, "Семья и люди", "Family & People", listOf(
            Pair("madre", "мама"), Pair("padre", "папа"), Pair("amigo", "друг"),
            Pair("familia", "семья"), Pair("niño", "мальчик")
        )),
        LessonInfo(4, "Природа и город", "Nature & City", listOf(
            Pair("sol", "солнце"), Pair("cielo", "небо"), Pair("árbol", "дерево"),
            Pair("pez", "рыба"), Pair("ciudad", "город")
        )),
        LessonInfo(5, "Действия и время", "Actions & Time", listOf(
            Pair("leer", "читать"), Pair("escribir", "писать"), Pair("correr", "бежать"),
            Pair("día", "день"), Pair("noche", "ночь")
        ))
    )

    // ── 3. ru_de: Немецкий для русскоязычных ─────────────────
    private val ruDeLessons = listOf(
        LessonInfo(1, "Приветствия и основы", "Greetings & Basics", listOf(
            Pair("hallo", "привет"), Pair("Katze", "кот"), Pair("Hund", "собака"),
            Pair("Haus", "дом"), Pair("Wasser", "вода")
        )),
        LessonInfo(2, "Еда и напитки", "Food & Drinks", listOf(
            Pair("Apfel", "яблоко"), Pair("Brot", "хлеб"), Pair("Milch", "молоко"),
            Pair("Kaffee", "кофе"), Pair("Tee", "чай")
        )),
        LessonInfo(3, "Семья и люди", "Family & People", listOf(
            Pair("Mutter", "мама"), Pair("Vater", "папа"), Pair("Freund", "друг"),
            Pair("Familie", "семья"), Pair("Junge", "мальчик")
        )),
        LessonInfo(4, "Природа и город", "Nature & City", listOf(
            Pair("Sonne", "солнце"), Pair("Himmel", "небо"), Pair("Baum", "дерево"),
            Pair("Fisch", "рыба"), Pair("Stadt", "город")
        )),
        LessonInfo(5, "Действия и время", "Actions & Time", listOf(
            Pair("lesen", "читать"), Pair("schreiben", "писать"), Pair("laufen", "бежать"),
            Pair("Tag", "день"), Pair("Nacht", "ночь")
        ))
    )

    // ── 4. en_ru: Русский для англоязычных ───────────────────
    private val enRuLessons = listOf(
        LessonInfo(1, "Основы и приветствия", "Greetings & Basics", listOf(
            Pair("привет", "hello"), Pair("кот", "cat"), Pair("собака", "dog"),
            Pair("дом", "house"), Pair("вода", "water")
        )),
        LessonInfo(2, "Еда и напитки", "Food & Drinks", listOf(
            Pair("яблоко", "apple"), Pair("хлеб", "bread"), Pair("молоко", "milk"),
            Pair("чай", "tea"), Pair("кофе", "coffee")
        )),
        LessonInfo(3, "Семья и друзья", "Family & Friends", listOf(
            Pair("мама", "mother"), Pair("папа", "father"), Pair("друг", "friend"),
            Pair("семья", "family"), Pair("мальчик", "boy")
        )),
        LessonInfo(4, "Природа и город", "Nature & City", listOf(
            Pair("солнце", "sun"), Pair("небо", "sky"), Pair("дерево", "tree"),
            Pair("рыба", "fish"), Pair("город", "city")
        )),
        LessonInfo(5, "Действия и время", "Actions & Time", listOf(
            Pair("читать", "read"), Pair("писать", "write"), Pair("бежать", "run"),
            Pair("день", "day"), Pair("ночь", "night")
        ))
    )

    // ── 5. es_ru: Русский для испаноязычных ──────────────────
    private val esRuLessons = listOf(
        LessonInfo(1, "Основы и приветствия", "Greetings & Basics", listOf(
            Pair("привет", "hola"), Pair("кот", "gato"), Pair("собака", "perro"),
            Pair("дом", "casa"), Pair("вода", "agua")
        )),
        LessonInfo(2, "Еда и напитки", "Food & Drinks", listOf(
            Pair("яблоко", "manzana"), Pair("хлеб", "pan"), Pair("молоко", "leche"),
            Pair("кофе", "café"), Pair("чай", "té")
        )),
        LessonInfo(3, "Семья и друзья", "Family & Friends", listOf(
            Pair("мама", "madre"), Pair("папа", "padre"), Pair("друг", "amigo"),
            Pair("семья", "familia"), Pair("мальчик", "niño")
        )),
        LessonInfo(4, "Природа и город", "Nature & City", listOf(
            Pair("солнце", "sol"), Pair("небо", "cielo"), Pair("дерево", "árbol"),
            Pair("рыба", "pez"), Pair("город", "ciudad")
        )),
        LessonInfo(5, "Действия и время", "Actions & Time", listOf(
            Pair("читать", "leer"), Pair("писать", "escribir"), Pair("бежать", "correr"),
            Pair("день", "día"), Pair("ночь", "noche")
        ))
    )

    // ── 6. en_ja: Японский для англоязычных ──────────────────
    private val enJaLessons = listOf(
        LessonInfo(1, "Основы и приветствия", "Greetings & Basics", listOf(
            Pair("こんにちは (konnichiwa)", "hello"), Pair("猫 (neko)", "cat"), Pair("犬 (inu)", "dog"),
            Pair("家 (ie)", "house"), Pair("水 (mizu)", "water")
        )),
        LessonInfo(2, "Food & Drinks", "Food & Drinks", listOf(
            Pair("林檎 (ringo)", "apple"), Pair("パン (pan)", "bread"), Pair("牛乳 (gyūnyū)", "milk"),
            Pair("お茶 (ocha)", "tea"), Pair("コーヒー (kōhī)", "coffee")
        )),
        LessonInfo(3, "Family & Friends", "Family & Friends", listOf(
            Pair("母 (haha)", "mother"), Pair("父 (chichi)", "father"), Pair("友達 (tomodachi)", "friend"),
            Pair("家族 (kazoku)", "family"), Pair("男の子 (otokonoko)", "boy")
        )),
        LessonInfo(4, "Nature & City", "Nature & City", listOf(
            Pair("太陽 (taiyō)", "sun"), Pair("空 (sora)", "sky"), Pair("木 (ki)", "tree"),
            Pair("魚 (sakana)", "fish"), Pair("町 (machi)", "city")
        )),
        LessonInfo(5, "Actions & Time", "Actions & Time", listOf(
            Pair("読む (yomu)", "read"), Pair("書く (kaku)", "write"), Pair("走る (hashiru)", "run"),
            Pair("日 (hi)", "day"), Pair("夜 (yoru)", "night")
        ))
    )

    // ── 7. en_es: Испанский для англоязычных ─────────────────
    private val enEsLessons = listOf(
        LessonInfo(1, "Greetings & Basics", "Greetings & Basics", listOf(
            Pair("hola", "hello"), Pair("gato", "cat"), Pair("perro", "dog"),
            Pair("casa", "house"), Pair("agua", "water")
        )),
        LessonInfo(2, "Food & Drinks", "Food & Drinks", listOf(
            Pair("manzana", "apple"), Pair("pan", "bread"), Pair("leche", "milk"),
            Pair("café", "coffee"), Pair("té", "tea")
        )),
        LessonInfo(3, "Family & Friends", "Family & Friends", listOf(
            Pair("madre", "mother"), Pair("padre", "father"), Pair("amigo", "friend"),
            Pair("familia", "family"), Pair("niño", "boy")
        )),
        LessonInfo(4, "Nature & City", "Nature & City", listOf(
            Pair("sol", "sun"), Pair("cielo", "sky"), Pair("árbol", "tree"),
            Pair("pez", "fish"), Pair("ciudad", "city")
        )),
        LessonInfo(5, "Actions & Time", "Actions & Time", listOf(
            Pair("leer", "read"), Pair("escribir", "write"), Pair("correr", "run"),
            Pair("día", "day"), Pair("noche", "night")
        ))
    )

    // ── 8. en_de: Немецкий для англоязычных ──────────────────
    private val enDeLessons = listOf(
        LessonInfo(1, "Greetings & Basics", "Greetings & Basics", listOf(
            Pair("hallo", "hello"), Pair("Katze", "cat"), Pair("Hund", "dog"),
            Pair("Haus", "house"), Pair("Wasser", "water")
        )),
        LessonInfo(2, "Food & Drinks", "Food & Drinks", listOf(
            Pair("Apfel", "apple"), Pair("Brot", "bread"), Pair("Milch", "milk"),
            Pair("Kaffee", "coffee"), Pair("Tee", "tea")
        )),
        LessonInfo(3, "Family & Friends", "Family & Friends", listOf(
            Pair("Mutter", "mother"), Pair("Vater", "father"), Pair("Freund", "friend"),
            Pair("Familie", "family"), Pair("Junge", "boy")
        )),
        LessonInfo(4, "Nature & City", "Nature & City", listOf(
            Pair("Sonne", "sun"), Pair("Himmel", "sky"), Pair("Baum", "tree"),
            Pair("Fisch", "fish"), Pair("Stadt", "city")
        )),
        LessonInfo(5, "Actions & Time", "Actions & Time", listOf(
            Pair("lesen", "read"), Pair("schreiben", "write"), Pair("laufen", "run"),
            Pair("Tag", "day"), Pair("Nacht", "night")
        ))
    )

    /**
     * Получить список всех уроков для конкретного курса (course_id).
     */
    fun getLessons(courseId: String): List<LessonInfo> {
        return when (courseId) {
            "ru_en" -> ruEnLessons
            "ru_es" -> ruEsLessons
            "ru_de" -> ruDeLessons
            "en_ru" -> enRuLessons
            "es_ru" -> esRuLessons
            "en_ja" -> enJaLessons
            "en_es" -> enEsLessons
            "en_de" -> enDeLessons
            else    -> ruEnLessons
        }
    }

    /**
     * Получить конкретный урок по courseId и lessonId.
     */
    fun getLesson(courseId: String, lessonId: Int): LessonInfo? {
        val lessons = getLessons(courseId)
        return lessons.firstOrNull { it.lessonId == lessonId } ?: lessons.firstOrNull()
    }

    /**
     * Получить слова конкретного урока.
     */
    fun getWordsForLesson(courseId: String, lessonId: Int): List<Pair<String, String>> {
        val lesson = getLesson(courseId, lessonId)
        return lesson?.words ?: getLessons(courseId).first().words
    }

    /**
     * Получить все доступные слова для курса (legacy или для генерации всех вариантов).
     */
    fun wordsByCourseId(courseId: String): List<Pair<String, String>> {
        return getLessons(courseId).flatMap { it.words }
    }

    /**
     * Получить слова по имени языка (legacy).
     */
    fun words(targetName: String): List<Pair<String, String>> {
        return when (targetName) {
            "English"  -> ruEnLessons.flatMap { it.words }
            "Español"  -> ruEsLessons.flatMap { it.words }
            "Deutsch"  -> ruDeLessons.flatMap { it.words }
            "Japanese" -> enJaLessons.flatMap { it.words }
            "Russian"  -> enRuLessons.flatMap { it.words }
            else       -> ruEnLessons.flatMap { it.words }
        }
    }
}
