package com.example.englishapp

import android.content.Context

/**
 * Strings — единая система локализации приложения.
 * Ключ -> [Русский, English]
 */
object Strings {

    private val map = mapOf(
        // Навигация и главное меню
        "menu" to listOf("Главная", "Home"),
        "dictionary" to listOf("Словарь", "Dictionary"),
        "top" to listOf("Топ", "Leaderboard"),
        "profile" to listOf("Профиль", "Profile"),
        "back_menu" to listOf("← Меню", "← Menu"),
        "back" to listOf("← Назад", "← Back"),
        "hello" to listOf("Привет, ", "Hello, "),
        "stories_count" to listOf("Историй: ", "Stories: "),
        "best" to listOf("Лучший результат: ", "Best score: "),
        "play" to listOf("Играть", "Play"),
        "new_story" to listOf("+ Новая история", "+ New story"),
        "story_n_of" to listOf("История %d из %d", "Story %d of %d"),
        "top_title" to listOf("Топ игроков", "Top Players"),
        "you" to listOf("(вы)", "(you)"),

        // Профиль и настройки
        "login_label" to listOf("Логин: ", "Username: "),
        "level" to listOf("Уровень: ", "Level: "),
        "xp_label" to listOf("XP: ", "XP: "),
        "choose_photo" to listOf("Выбрать фото", "Choose photo"),
        "photo_error" to listOf("Не удалось загрузить фото", "Could not load photo"),
        "nick_label" to listOf("Ник", "Nickname"),
        "save" to listOf("Сохранить", "Save"),
        "nick_saved" to listOf("Ник сохранён", "Nickname saved"),
        "app_language" to listOf("Язык приложения", "App Language"),
        "lesson_size" to listOf("Вопросов в уроке", "Questions per lesson"),
        "theme" to listOf("Тема оформления", "Theme"),
        "theme_auto" to listOf("Как на устройстве", "System default"),
        "theme_light" to listOf("Светлая", "Light"),
        "theme_dark" to listOf("Тёмная", "Dark"),
        "sound_effects" to listOf("Звуковые эффекты", "Sound effects"),
        "sound_on" to listOf("Включены", "Enabled"),
        "sound_off" to listOf("Выключены", "Disabled"),
        "reset" to listOf("Сбросить прогресс", "Reset progress"),
        "reset_q" to listOf("Сбросить весь прогресс?", "Reset all progress?"),
        "reset_msg" to listOf("XP и лучшие результаты будут удалены.", "All XP and high scores will be deleted."),
        "yes" to listOf("Да", "Yes"),
        "no" to listOf("Отмена", "Cancel"),
        "progress_reset" to listOf("Прогресс сброшен", "Progress reset"),
        "logout" to listOf("Выйти из профиля", "Log out"),
        "nick_len_error" to listOf("Ник от 3 до 12 символов", "Nickname must be 3 to 12 characters"),

        // Курсы
        "add_course" to listOf("+ Курс", "+ Course"),
        "add_course_title" to listOf("Добавить курс", "Add Course"),
        "my_courses" to listOf("Мои курсы", "My courses"),
        "start_learning" to listOf("Доступные курсы", "Available courses"),
        "more_courses" to listOf("▸ Больше курсов", "▸ More courses"),
        "course_section" to listOf("Раздел ", "Section "),
        "lang_change_warn" to listOf("Смена языка интерфейса", "Interface language change"),
        "from_beginning" to listOf("С первого урока", "Start from the beginning"),
        "placement_test" to listOf("Тест на уровень", "Placement Test"),
        "manage_courses" to listOf("Управление курсами", "Manage courses"),
        "gems" to listOf("Алмазы: ", "Gems: "),
        "streak" to listOf("Серия: ", "Streak: "),
        "delete_course_q" to listOf("Удалить курс?", "Delete course?"),
        "delete_course_msg" to listOf("Прогресс будет удалён безвозвратно.", "Course progress will be permanently lost."),
        "cannot_delete_last" to listOf("Нельзя удалить единственный курс.", "Cannot delete your only active course."),
        "delete" to listOf("Удалить", "Delete"),
        "russian" to listOf("Русский", "Russian"),
        "unlock_prev_first" to listOf("Сначала пройдите предыдущий урок 🔒", "Complete the previous lesson first 🔒"),

        // Duolingo элементы и карта
        "section_unit" to listOf("РАЗДЕЛ 1, ЭТАП %d", "SECTION 1, UNIT %d"),
        "guidebook" to listOf("Справочник", "Guidebook"),
        "guidebook_title" to listOf("Справочник раздела", "Unit Guidebook"),
        "guidebook_desc" to listOf("Ключевые слова и фразы для закрепления:", "Key vocabulary and phrases for this unit:"),
        "quests_title" to listOf("Задания дня", "Daily Quests"),
        "quests_sub" to listOf("Выполняйте задания и получайте алмазы!", "Complete daily quests and earn gems!"),
        "quest_lesson_title" to listOf("Пройти 1 урок", "Complete 1 lesson"),
        "quest_xp_title" to listOf("Заработать 30 XP", "Earn 30 XP"),
        "quest_audio_title" to listOf("Пройти задание на слух", "Complete an audio exercise"),
        "quest_words_title" to listOf("Повторить 5 слов в словаре", "Review 5 words in dictionary"),
        "claim" to listOf("Забрать", "Claim"),
        "claimed" to listOf("Получено ✓", "Claimed ✓"),
        "in_progress" to listOf("В процессе (%d%%)", "In progress (%d%%)"),
        "chest_title" to listOf("Сундук с сокровищами! 🎁", "Treasure Chest! 🎁"),
        "chest_opened_already" to listOf("Вы уже открыли этот сундук!", "You have already opened this chest!"),
        "chest_reward" to listOf("Поздравляем! Вы получили +%d 💎 алмазов!", "Awesome! You received +%d 💎 gems!"),
        "chest_locked" to listOf("Пройдите предыдущие уроки, чтобы открыть сундук 🔒", "Complete previous lessons to unlock this chest 🔒"),
        "lesson_start" to listOf("НАЧАТЬ", "START"),
        "lesson_practice" to listOf("ПОВТОРИТЬ", "PRACTICE"),
        "listening_exercise" to listOf("Задание на слух", "Listening Practice"),
        "speaking_exercise" to listOf("Разговорная практика", "Speaking Practice"),
        "unit_trophy" to listOf("Финал раздела", "Unit Trophy"),
        "tap_to_listen" to listOf("🔊 [Нажмите для звука]", "🔊 [Tap to listen]"),
        "cat_encouragement" to listOf("Ты отлично справляешься! 🌟", "You're doing great! 🌟"),
        "streak_toast" to listOf("🔥 Ваша серия: %d дн.! Занимайтесь каждый день!", "🔥 Current streak: %d day(s)! Practice daily!"),
        "gems_toast" to listOf("💎 Алмазы: %d", "💎 Gems: %d"),
        "module_lesson_format" to listOf("Модуль %d • Урок %d", "Module %d • Lesson %d"),
        "great_btn" to listOf("Ура! 💎", "Great! 💎"),
        "speaking_review" to listOf("Разговорная практика", "Speaking Practice"),
        "module_chest" to listOf("Сундук Модуля %d", "Module %d Chest"),
        "module_trophy" to listOf("Финал Модуля %d", "Module %d Trophy"),

        // Модули
        "module_1_sub" to listOf("МОДУЛЬ 1 • РАЗДЕЛ 1", "MODULE 1 • SECTION 1"),
        "module_1_title" to listOf("Приветствия и основы", "Greetings & Basics"),
        "module_2_sub" to listOf("МОДУЛЬ 2 • РАЗДЕЛ 2", "MODULE 2 • SECTION 2"),
        "module_2_title" to listOf("Город и действия", "City & Actions"),
        "module_2_btn1" to listOf("Город и природа", "Nature & City"),
        "module_2_btn2" to listOf("Действия и время", "Actions & Time"),
        "welcome_module_2" to listOf("🎉 Поздравляем! Вы перешли во 2 модуль!", "🎉 Awesome! Welcome to Module 2!"),

        // Игровой процесс (GameActivity)
        "prompt_choose_translation" to listOf("Выберите перевод слова", "Choose the correct translation"),
        "prompt_choose_word" to listOf("Выберите слово на языке %s", "Choose the word in %s"),
        "prompt_write_translation" to listOf("Напишите перевод слова", "Write translation in your language"),
        "prompt_listen_choose" to listOf("🎧 Послушайте и выберите перевод", "🎧 Listen and select the translation"),
        "prompt_assemble" to listOf("🧩 Соберите перевод из слов:", "🧩 Assemble the translation:"),
        "enter_answer" to listOf("Введите ответ", "Please enter an answer"),
        "your_answer_hint" to listOf("Ваш ответ", "Your answer"),
        "check" to listOf("ПРОВЕРИТЬ", "CHECK"),
        "next" to listOf("Дальше →", "Next →"),
        "finish" to listOf("Завершить", "Finish"),
        "awesome" to listOf("Верно!", "Awesome!"),
        "correct_answer_is" to listOf("Правильно: ", "Correct answer: "),
        "lesson_completed" to listOf("Урок пройден! 🎉", "Lesson Completed! 🎉"),
        "lesson_retry_title" to listOf("Попробуй ещё раз! 💪", "Keep practicing! 💪"),
        "correct_count" to listOf("Верно", "Correct"),
        "done" to listOf("ГОТОВО", "CONTINUE"),
        "retry" to listOf("ЕЩЁ РАЗ", "RETRY"),
        "next_lesson_unlocked" to listOf("🎉 Открыт следующий урок!", "🎉 Next lesson unlocked!"),

        // Словарь (DictionaryActivity)
        "dictionary_title" to listOf("Мой словарь", "My Dictionary"),
        "dictionary_word_hint" to listOf("Слово", "Word"),
        "dictionary_trans_hint" to listOf("Перевод", "Translation"),
        "dictionary_add_btn" to listOf("Добавить", "Add"),
        "dictionary_hint_delete" to listOf("Долгое нажатие на слово: удалить", "Long press on a word to delete"),
        "dictionary_delete_q" to listOf("Удалить слово?", "Delete word?"),
        "dictionary_word_added" to listOf("Слово добавлено", "Word added"),
        "dictionary_fill_both" to listOf("Заполните оба поля", "Please fill in both fields"),
        "enter_word_error" to listOf("Введите слово", "Enter a word"),
        "enter_trans_error" to listOf("Введите перевод", "Enter translation"),

        // Профиль чужого игрока (UserProfileActivity)
        "user_profile_header" to listOf("Профиль игрока", "Player Profile"),
        "stats_title" to listOf("Статистика", "Statistics"),
        "stat_total_xp" to listOf("⚡ Всего XP", "⚡ Total XP"),
        "stat_streak_days" to listOf("🔥 Дней ударно", "🔥 Day Streak"),
        "stat_friends" to listOf("👥 Друзей", "👥 Friends"),
        "bio_title" to listOf("О себе", "About Me"),
        "studying_langs_title" to listOf("Изучаемые языки", "Languages Studied"),
        "default_bio" to listOf("Учу языки в Cap On Cat! 🚀", "Learning languages with Cap On Cat! 🚀"),
        "my_profile_bio" to listOf("Мой профиль в Cap On Cat 🌟", "My Cap On Cat profile 🌟"),
        "friend_added" to listOf("добавлен(а) в друзья! 🎉", "added to friends! 🎉"),
        "friend_removed" to listOf("удален(а) из друзей", "removed from friends"),
        "btn_is_you" to listOf("Это ваш профиль", "This is your profile"),
        "btn_in_friends" to listOf("✓ В друзьях (Удалить)", "✓ Friends (Remove)"),
        "btn_add_friend" to listOf("➕ Добавить в друзья", "➕ Add to Friends"),
        "user_section_badge" to listOf("Раздел %d • %d%%", "Section %d • %d%%"),

        // Авторизация (LoginActivity)
        "login_title" to listOf("Cap On Cat", "Cap On Cat"),
        "login_subtitle" to listOf("Учи языки каждый день", "Learn languages every day"),
        "login_hint" to listOf("Логин", "Username"),
        "password_hint" to listOf("Пароль (от 4 символов)", "Password (min 4 chars)"),
        "btn_login" to listOf("Войти", "Sign In / Register"),
        "login_empty_error" to listOf("Введите логин", "Enter username"),
        "login_empty_toast" to listOf("Логин не может быть пустым", "Username cannot be empty"),
        "password_short_error" to listOf("Пароль минимум 4 символа", "Password must be at least 4 characters"),
        "password_short_toast" to listOf("Пароль слишком короткий", "Password is too short"),
        "invalid_password" to listOf("Неверный пароль", "Incorrect password"),
        "registered_toast" to listOf("Регистрация выполнена", "Registration successful"),

        // Тест на определение уровня (PlacementTestActivity)
        "placement_test_title" to listOf("Тест на уровень", "Placement Test"),
        "placement_test_completed" to listOf("Тест завершён!", "Placement Test Completed!"),
        "placement_test_result" to listOf("Верно: %d из %d (%d%%)\n%s", "Score: %d of %d (%d%%)\n%s"),
        "placement_start_section" to listOf("Вы начнёте с %d-го раздела", "You will start from Section %d"),
        "start_learning_btn" to listOf("Начать учить!", "Start Learning!"),
        "how_to_start" to listOf("С чего начнём?", "How would you like to start?"),
        "lang_switch_title" to listOf("Смена языка", "Language Change"),
        "continue_btn" to listOf("Продолжить", "Continue"),

        // Истории (Stories)
        "new_story_for" to listOf("Новая история: %s", "New Story: %s"),
        "story_title_hint" to listOf("Название", "Title"),
        "story_text_hint" to listOf("Текст истории", "Story text"),
        "story_title_short" to listOf("Название минимум 3 символа", "Title must be at least 3 characters"),
        "story_text_short" to listOf("Текст минимум 10 символов", "Text must be at least 10 characters"),
        "check_form_fields" to listOf("Проверьте поля формы", "Please check form fields"),
        "story_saved" to listOf("История сохранена", "Story saved"),
        "first_story" to listOf("Это первая история", "This is the first story"),
        "last_story" to listOf("Это последняя история", "This is the last story")
    )

    // t = translate: вернуть текст на текущем языке приложения
    fun t(context: Context, key: String): String {
        val values = map[key] ?: return key
        return if (Storage.getLang(context) == "en") values[1] else values[0]
    }

    // t с подстановкой аргументов (String.format)
    fun t(context: Context, key: String, vararg formatArgs: Any): String {
        val raw = t(context, key)
        return try {
            String.format(raw, *formatArgs)
        } catch (e: Exception) {
            raw
        }
    }
}
