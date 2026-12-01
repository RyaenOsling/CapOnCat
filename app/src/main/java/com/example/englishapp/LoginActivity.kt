package com.example.englishapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Если пользователь уже входил и не выходил, сразу открываем меню.
        val current = Storage.getCurrent(this)
        if (current.isNotEmpty() && Storage.userExists(this, current)) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_login)

        val tvLoginTitle = findViewById<TextView>(R.id.tvLoginTitle)
        val tvLoginSubtitle = findViewById<TextView>(R.id.tvLoginSubtitle)
        val etLogin = findViewById<EditText>(R.id.etLogin)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)

        tvLoginTitle.text = Strings.t(this, "login_title")
        tvLoginSubtitle.text = Strings.t(this, "login_subtitle")
        etLogin.hint = Strings.t(this, "login_hint")
        etPassword.hint = Strings.t(this, "password_hint")
        btnLogin.text = Strings.t(this, "btn_login")

        btnLogin.setOnClickListener {
            val login = etLogin.text.toString().trim()
            val password = etPassword.text.toString()

            // Проверка полей
            if (login.isEmpty()) {
                SoundManager.playWrong(this)
                etLogin.error = Strings.t(this, "login_empty_error")
                Toast.makeText(this, Strings.t(this, "login_empty_toast"), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (password.length < 4) {
                SoundManager.playWrong(this)
                etPassword.error = Strings.t(this, "password_short_error")
                Toast.makeText(this, Strings.t(this, "password_short_toast"), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Администратор
            if (login == Storage.ADMIN_LOGIN) {
                if (password == Storage.ADMIN_PASSWORD) {
                    SoundManager.playCorrect(this)
                    startActivity(Intent(this, AdminActivity::class.java))
                    finish()
                } else {
                    SoundManager.playWrong(this)
                    etPassword.error = Strings.t(this, "invalid_password")
                    Toast.makeText(this, Strings.t(this, "invalid_password"), Toast.LENGTH_SHORT).show()
                }
                return@setOnClickListener
            }

            if (Storage.userExists(this, login)) {
                // Пользователь есть: проверяем пароль
                if (Storage.checkPassword(this, login, password)) {
                    SoundManager.playCorrect(this)
                    openMain(login)
                } else {
                    SoundManager.playWrong(this)
                    etPassword.error = Strings.t(this, "invalid_password")
                    Toast.makeText(this, Strings.t(this, "invalid_password"), Toast.LENGTH_SHORT).show()
                }
            } else {
                // Пользователя нет: регистрируем
                Storage.registerUser(this, login, password)
                SoundManager.playCorrect(this)
                Toast.makeText(this, Strings.t(this, "registered_toast"), Toast.LENGTH_SHORT).show()
                openMain(login)
            }
        }
    }

    // Запомнить пользователя и открыть главное меню
    private fun openMain(login: String) {
        Storage.setCurrent(this, login)
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
