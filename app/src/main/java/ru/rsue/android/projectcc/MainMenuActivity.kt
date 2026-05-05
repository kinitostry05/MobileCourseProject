package ru.rsue.android.projectcc

import android.app.DatePickerDialog
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.Calendar

class MainMenuActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_menu)

        // --- 1. ИНИЦИАЛИЗАЦИЯ ---
        val etFrom = findViewById<AutoCompleteTextView>(R.id.etFrom)
        val etTo = findViewById<AutoCompleteTextView>(R.id.etTo)
        val etDate = findViewById<EditText>(R.id.etDate)
        val etTime = findViewById<AutoCompleteTextView>(R.id.etTime)
        val etTickets = findViewById<EditText>(R.id.etTickets)
        val btnOrder = findViewById<Button>(R.id.btnOrder)
        val recyclerView = findViewById<RecyclerView>(R.id.rvPopular)
        val btnHome = findViewById<ImageView>(R.id.btnNavHome)
        val btnProfile = findViewById<ImageView>(R.id.btnNavProfile)

        // --- 2. НАСТРОЙКА СПИСКОВ ГОРОДОВ ---
        // Используем AllCityNames для выпадающего списка
        val comboAdapter = ArrayAdapter(this, R.layout.item_dropdown, CityData.allCityNames)
        etFrom.setAdapter(comboAdapter)
        etTo.setAdapter(comboAdapter)

        // Показ списка сразу при клике
        val showListListener = View.OnClickListener { (it as? AutoCompleteTextView)?.showDropDown() }
        etFrom.setOnClickListener(showListListener)
        etTo.setOnClickListener(showListListener)

        // Настройка карточек (ТОЛЬКО популярные из CityData.popularCities)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = CityAdapter(CityData.popularCities) { selectedCity ->
            etTo.setText(selectedCity)
            etTo.dismissDropDown()
        }

        // --- 3. ДАТА, ВРЕМЯ И БИЛЕТЫ ---
        etDate.isFocusable = false
        etDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(this, { _, year, month, day ->
                val selectedDate = String.format("%02d.%02d.%d", day, month + 1, year)
                etDate.setText(selectedDate)
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }

        val flightTimes = listOf("08:30", "12:00", "15:45", "19:00", "22:15")
        etTime.setAdapter(ArrayAdapter(this, R.layout.item_dropdown, flightTimes))
        etTime.isFocusable = false
        etTime.setOnClickListener { etTime.showDropDown() }

        etTickets.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val count = s.toString().toIntOrNull()
                if (count != null && count > 10) {
                    etTickets.setText("10")
                    etTickets.setSelection(etTickets.text.length)
                    Toast.makeText(applicationContext, "Максимум 10 билетов", Toast.LENGTH_SHORT).show()
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // --- 4. НАВИГАЦИЯ ---
        btnHome.setColorFilter(Color.BLACK) // Активная иконка
        btnProfile.setColorFilter(Color.GRAY)
        btnProfile.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
            overridePendingTransition(0, 0)
        }

        // --- 5. ЛОГИКА ЗАКАЗА (Кнопка с валидацией городов) ---
        btnOrder.setOnClickListener {
            val from = etFrom.text.toString().trim()
            val to = etTo.text.toString().trim()
            val date = etDate.text.toString().trim()
            val time = etTime.text.toString().trim()
            val tickets = etTickets.text.toString().trim()

            // Список разрешенных городов
            val validCities = CityData.allCityNames

            when {
                // 1. Проверка на пустые поля
                from.isEmpty() -> etFrom.error = "Введите город отправления"
                to.isEmpty() -> etTo.error = "Введите город прибытия"
                date.isEmpty() -> etDate.error = "Выберите дату"
                time.isEmpty() -> etTime.error = "Выберите время"
                tickets.isEmpty() -> etTickets.error = "Укажите количество"

                // 2. Проверка: есть ли такие города в нашем списке
                !validCities.contains(from) -> {
                    etFrom.error = "Такого города нет в списке"
                    Toast.makeText(this, "Выберите город отправления из списка", Toast.LENGTH_SHORT).show()
                }
                !validCities.contains(to) -> {
                    etTo.error = "Такого города нет в списке"
                    Toast.makeText(this, "Выберите город прибытия из списка", Toast.LENGTH_SHORT).show()
                }

                // 3. Проверка на совпадение городов
                from.equals(to, ignoreCase = true) -> {
                    etTo.error = "Города не могут совпадать"
                    Toast.makeText(this, "Выберите разные города!", Toast.LENGTH_SHORT).show()
                }

                // 4. Если всё верно — переход на оплату
                else -> {
                    val intent = Intent(this, PaymentActivity::class.java).apply {
                        putExtra("FROM", from)
                        putExtra("TO", to)
                        putExtra("DATE", date)
                        putExtra("TIME", time)
                        putExtra("COUNT", tickets)
                    }
                    startActivity(intent)
                }
            }
        }

    }
}
