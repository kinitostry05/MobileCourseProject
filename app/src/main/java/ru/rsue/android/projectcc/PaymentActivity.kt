package ru.rsue.android.projectcc

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.rsue.android.projectcc.DB.AppDatabase

class PaymentActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment)

        val etCardNumber = findViewById<EditText>(R.id.etCardNumber)
        val etExpiry = findViewById<EditText>(R.id.etExpiry)
        val etCVV = findViewById<EditText>(R.id.etCVV)
        val btnPay = findViewById<Button>(R.id.btnPay)
        val btnCancel = findViewById<Button>(R.id.btnCancel)

        // Авто-вставка слеша для срока действия
        etExpiry.addTextChangedListener(object : TextWatcher {
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val input = s.toString()

                // 1. Авто-вставка слеша после 2-й цифры
                if (start == 1 && before == 0 && count == 1) {
                    etExpiry.setText("$s/")
                    etExpiry.setSelection(etExpiry.text.length)
                }

                // 2. Проверка корректности (когда введены все 5 символов ММ/ГГ)
                if (input.length == 5) {
                    val month = input.substring(0, 2).toIntOrNull() ?: 0
                    val year = input.substring(3, 5).toIntOrNull() ?: 0

                    // Получаем текущий год (последние 2 цифры, например 24)
                    val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR) % 100

                    if (month !in 1..12) {
                        etExpiry.error = "Месяц от 01 до 12"
                    } else if (year < currentYear) {
                        etExpiry.error = "Карта просрочена"
                    }
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun afterTextChanged(s: Editable?) {}
        })

        btnPay.setOnClickListener {
            val cardNumber = etCardNumber.text.toString().trim()
            val expiry = etExpiry.text.toString().trim()
            val cvv = etCVV.text.toString().trim()

            // ПРОВЕРКА ПРИ НАЖАТИИ
            val isExpiryValid = if (expiry.length == 5) {
                val m = expiry.substring(0, 2).toIntOrNull() ?: 0
                m in 1..12 // Проверяем только месяц, так как год может быть любым будущим
            } else false

            when {
                cardNumber.length < 16 -> etCardNumber.error = "Нужно 16 цифр"
                !isExpiryValid -> etExpiry.error = "Неверный формат ММ/ГГ"
                cvv.length < 3 -> etCVV.error = "Нужно 3 цифры"

                else -> {
                    // Сохранение в БД...
                    val prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)
                    val currentUserEmail = prefs.getString("CURRENT_USER_EMAIL", "") ?: ""

                    // 2. Создаем объект билета для БД
                    val newTicket = Ticket(
                        userEmail = currentUserEmail, // Привязка к юзеру
                        fromCity = intent.getStringExtra("FROM") ?: "-",
                        toCity = intent.getStringExtra("TO") ?: "-",
                        date = intent.getStringExtra("DATE") ?: "-",
                        time = intent.getStringExtra("TIME") ?: "-",
                        count = intent.getStringExtra("COUNT") ?: "1"
                    )

                    // 3. Сохраняем в БД через корутину
                    saveTicketToDb(newTicket)
                }
            }
        }

        btnCancel.setOnClickListener { finish() }
    }

    private fun saveTicketToDb(ticket: Ticket) {
        val db = AppDatabase.getDatabase(this)

        lifecycleScope.launch(Dispatchers.IO) {
            db.appDao().addTicket(ticket)

            withContext(Dispatchers.Main) {
                Toast.makeText(this@PaymentActivity, "Оплата успешно проведена!", Toast.LENGTH_SHORT).show()

                val intent = Intent(this@PaymentActivity, ProfileActivity::class.java)
                startActivity(intent)

                finish()
            }
        }
    }
}
