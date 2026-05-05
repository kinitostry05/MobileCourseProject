package ru.rsue.android.projectcc

import android.content.Intent
import android.os.Bundle
import android.util.Patterns // Для проверки формата почты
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

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val butent = findViewById<Button>(R.id.ButSenLet)

        val newacc = findViewById<TextView>(R.id.addacc)
        newacc.setOnClickListener {
            startActivity(Intent(this, RegistrActivity::class.java))
        }

        val forgpass = findViewById<TextView>(R.id.textForgotPassword)
        forgpass.setOnClickListener {
            startActivity(Intent(this, ForgetActivity::class.java))
        }

        butent.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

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
                    val db = AppDatabase.getDatabase(this)

                    lifecycleScope.launch(Dispatchers.IO) {
                        val user = db.appDao().getUser(email)

                        withContext(Dispatchers.Main) {
                            if (user != null && user.password == password) {
                                val prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)
                                prefs.edit().putString("CURRENT_USER_EMAIL", email).apply()

                                val intent = Intent(this@LoginActivity, WelcomeActivity::class.java)
                                intent.putExtra("USER_NAME", email)
                                startActivity(intent)
                                finish()
                            } else {
                                Toast.makeText(this@LoginActivity, "Неверная почта или пароль", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            }
        }
    }
}
