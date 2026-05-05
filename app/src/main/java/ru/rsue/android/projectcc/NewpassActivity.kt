package ru.rsue.android.projectcc

import android.content.Intent
import android.os.Bundle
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

class NewpassActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_newpass)

        // etEmail в XML используется как поле первого ввода пароля
        val etPassword = findViewById<EditText>(R.id.etEmail)
        val etPasswordRepeat = findViewById<EditText>(R.id.etPasswordRepeat)
        val btnConfirm = findViewById<Button>(R.id.ButSenLet)
        val tvBack = findViewById<TextView>(R.id.mainmenutext)

        val userEmail = intent.getStringExtra("USER_EMAIL") ?: ""

        btnConfirm.setOnClickListener {
            val pass = etPassword.text.toString().trim()
            val passRepeat = etPasswordRepeat.text.toString().trim()

            // ПРОВЕРКИ
            when {
                pass.isEmpty() || passRepeat.isEmpty() -> {
                    Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show()
                }
                // Проверка на длину пароля (минимум 4 символа)
                pass.length < 4 -> {
                    etPassword.error = "Пароль должен быть не меньше 4 символов"
                }
                // Проверка на совпадение
                pass != passRepeat -> {
                    etPasswordRepeat.error = "Пароли не совпадают"
                }
                else -> {
                    // Если всё Ок — обновляем в БД
                    updatePasswordInDb(userEmail, pass)
                }
            }
        }

        tvBack.setOnClickListener { finish() }
    }

    private fun updatePasswordInDb(email: String, newPass: String) {
        val db = AppDatabase.getDatabase(this)
        lifecycleScope.launch(Dispatchers.IO) {
            // Используем метод точечного обновления из DAO
            db.appDao().updatePassword(email, newPass)

            withContext(Dispatchers.Main) {
                Toast.makeText(this@NewpassActivity, "Пароль успешно изменен!", Toast.LENGTH_SHORT).show()

                val intent = Intent(this@NewpassActivity, LoginActivity::class.java)
                // Очищаем историю, чтобы нельзя было вернуться назад к смене пароля
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
        }
    }
}
