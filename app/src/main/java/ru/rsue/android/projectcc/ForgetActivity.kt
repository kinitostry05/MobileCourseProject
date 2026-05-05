package ru.rsue.android.projectcc

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Patterns // Добавили для проверки почты
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.rsue.android.projectcc.DB.AppDatabase

class ForgetActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forget)

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val btnSend = findViewById<Button>(R.id.ButSenLet)
        val notification = findViewById<TextView>(R.id.notificationToast)
        val tvMainMenu = findViewById<TextView>(R.id.mainmenutext)

        val db = AppDatabase.getDatabase(this)

        btnSend.setOnClickListener {
            val email = etEmail.text.toString().trim()

            // ОБНОВЛЕННАЯ ПРОВЕРКА
            when {
                email.isEmpty() -> {
                    etEmail.error = "Введите почту"
                }
                // Проверка на наличие @ и точки
                !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                    etEmail.error = "Некорректный формат почты"
                }
                else -> {
                    // Если почта введена верно, проверяем в БД
                    checkUserAndSend(db, email, btnSend, notification)
                }
            }
        }

        tvMainMenu.setOnClickListener {
            finish()
        }
    }

    // Вынесли логику в отдельную функцию для чистоты
    private fun checkUserAndSend(db: AppDatabase, email: String, btnSend: Button, notification: View) {
        lifecycleScope.launch(Dispatchers.IO) {
            val user = db.appDao().getUser(email)

            withContext(Dispatchers.Main) {
                if (user != null) {
                    notification.visibility = View.VISIBLE
                    btnSend.isEnabled = false

                    Handler(Looper.getMainLooper()).postDelayed({
                        val intent = Intent(this@ForgetActivity, NewpassActivity::class.java)
                        intent.putExtra("USER_EMAIL", email)
                        startActivity(intent)
                        finish()
                    }, 5000)
                } else {
                    Toast.makeText(this@ForgetActivity, "Пользователь не найден", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
