package com.example.englishapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class AdminActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin)

        val etProfile = findViewById<EditText>(R.id.etProfile)
        val btnEnter = findViewById<Button>(R.id.btnEnterProfile)
        val btnExit = findViewById<Button>(R.id.btnAdminExit)

        // Войти под любым профилем для теста
        btnEnter.setOnClickListener {
            val login = etProfile.text.toString().trim()

            if (login.isEmpty()) {
                etProfile.error = "Введите логин профиля"
                return@setOnClickListener
            }
            if (login == Storage.ADMIN_LOGIN) {
                etProfile.error = "Имя admin зарезервировано"
                return@setOnClickListener
            }

            // Если профиля нет, создаём с паролем 1234
            if (!Storage.userExists(this, login)) {
                Storage.registerUser(this, login, "1234")
                Toast.makeText(this, "Профиль создан, пароль 1234", Toast.LENGTH_SHORT).show()
            }

            Storage.setCurrent(this, login)
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        // Выход на экран входа
        btnExit.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }
}
