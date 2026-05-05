package ru.rsue.android.projectcc

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.rsue.android.projectcc.DB.AppDatabase

class WelcomeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_welcome)

        val tvWelcome = findViewById<TextView>(R.id.tvWelcomeName)

        // 1. Получаем email текущего пользователя из SharedPreferences
        val userPrefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)
        val currentUserEmail = userPrefs.getString("CURRENT_USER_EMAIL", "") ?: ""

        val db = AppDatabase.getDatabase(this)

        // 2. Загружаем имя из БД
        lifecycleScope.launch(Dispatchers.IO) {
            val user = db.appDao().getUser(currentUserEmail)

            withContext(Dispatchers.Main) {
                // Если у пользователя есть имя в БД — пишем его, иначе — "Пользователь"
                val displayName = if (!user?.name.isNullOrEmpty()) user?.name else "Пользователь"
                tvWelcome.text = "Добро\nпожаловать,\n$displayName"
            }
        }

        // 3. Логика ожидания (3 секунды) и переход
        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this, MainMenuActivity::class.java)
            startActivity(intent)
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }, 3000)
    }
}
