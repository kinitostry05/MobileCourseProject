package ru.rsue.android.projectcc

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.rsue.android.projectcc.DB.AppDatabase

class RegistrActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registr)

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnRegister = findViewById<Button>(R.id.ButSenLet)
        val auttext = findViewById<TextView>(R.id.mainmenutext)

        auttext.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }

        btnRegister.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val db = AppDatabase.getDatabase(this)

            when {
                email.isEmpty() -> etEmail.error = "Введите почту"
                password.isEmpty() -> etPassword.error = "Введите пароль"

                !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                    etEmail.error = "Некорректный формат почты"
                }

                password.length < 4 -> {
                    etPassword.error = "Пароль должен быть не меньше 4 символов"
                }

                else -> {
                    lifecycleScope.launch(Dispatchers.IO) {
                        val existingUser = db.appDao().getUser(email)

                        withContext(Dispatchers.Main) {
                            if (existingUser != null) {
                                etEmail.error = "Эта почта уже занята"
                                Toast.makeText(this@RegistrActivity, "Пользователь уже существует", Toast.LENGTH_SHORT).show()
                            } else {
                                saveUserToDb(db, email, password)
                            }
                        }
                    }
                }
            }
        }
    }
    private fun saveUserToDb(db: AppDatabase, email: String, password: String) {
        lifecycleScope.launch(Dispatchers.IO) {
            val newUser = User(email, password)
            db.appDao().registerUser(newUser)

            withContext(Dispatchers.Main) {
                // Сохраняем сессию
                val prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)
                prefs.edit().putString("CURRENT_USER_EMAIL", email).apply()

                Toast.makeText(this@RegistrActivity, "Регистрация успешна!", Toast.LENGTH_SHORT).show()

                // Переход на экран приветствия
                val intent = Intent(this@RegistrActivity, WelcomeActivity::class.java)
                intent.putExtra("USER_NAME", email)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
        }
    }
}
