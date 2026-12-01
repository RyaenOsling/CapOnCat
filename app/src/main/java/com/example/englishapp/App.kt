package com.example.englishapp

import android.app.Application

import com.example.englishapp.database.AppDatabase

// Запускается один раз при старте приложения: инициализируем БД и применяем тему
class App : Application() {
    override fun onCreate() {
        super.onCreate()
        AppDatabase.getInstance(this)
        Storage.applyTheme(this)
        SoundManager.init(this)
    }
}
