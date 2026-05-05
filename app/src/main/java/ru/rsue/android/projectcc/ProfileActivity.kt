package ru.rsue.android.projectcc

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.rsue.android.projectcc.DB.AppDatabase
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

class ProfileActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var currentUserEmail: String
    private lateinit var tvName: TextView
    private lateinit var ivAvatar: ImageView

    // 1. Выбор фото с копированием во внутреннюю память (чтобы не было вылетов)
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            val localUri = copyImageToInternalStorage(it)
            if (localUri != null) {
                ivAvatar.setImageURI(localUri)
                saveAvatarToDb(localUri.toString())
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        // Инициализация View
        val tvEmpty = findViewById<TextView>(R.id.tvEmptyState)
        val recyclerView = findViewById<RecyclerView>(R.id.rvTickets)
        val btnHome = findViewById<ImageView>(R.id.btnNavHome)
        val btnProfile = findViewById<ImageView>(R.id.btnNavProfile)
        val tvEmail = findViewById<TextView>(R.id.tvProfileEmail)
        val btnLogout = findViewById<ImageView>(R.id.btnLogout)
        tvName = findViewById(R.id.tvProfileName)
        ivAvatar = findViewById(R.id.ivProfileAvatar)

        db = AppDatabase.getDatabase(this)
        val userPrefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)
        currentUserEmail = userPrefs.getString("CURRENT_USER_EMAIL", "") ?: ""
        tvEmail.text = currentUserEmail

        // Навигация
        btnProfile.setColorFilter(Color.BLACK)
        btnHome.setColorFilter(Color.GRAY)
        btnHome.setOnClickListener {
            val intent = Intent(this, MainMenuActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            overridePendingTransition(0, 0)
        }

        // Загрузка данных пользователя и билетов
        loadData(tvEmpty, recyclerView)

        // Обработчики кликов
        tvName.setOnClickListener { showEditNameDialog() }
        ivAvatar.setOnClickListener { pickImageLauncher.launch("image/*") }
        btnLogout.setOnClickListener { showLogoutDialog() }
    }

    private fun loadData(tvEmpty: TextView, recyclerView: RecyclerView) {
        lifecycleScope.launch(Dispatchers.IO) {
            val user = db.appDao().getUser(currentUserEmail)
            val allTickets = db.appDao().getUserTickets(currentUserEmail)

            withContext(Dispatchers.Main) {
                // Имя
                tvName.text = if (!user?.name.isNullOrEmpty()) user?.name else "Имя"

                // Аватар (с защитой от ошибок чтения)
                user?.avatarPath?.let { path ->
                    try {
                        ivAvatar.setImageURI(Uri.parse(path))
                    } catch (e: Exception) {
                        ivAvatar.setImageResource(R.drawable.avatar)
                    }
                }

                // Настройка списка билетов
                setupRecyclerView(allTickets, recyclerView, tvEmpty)
            }
        }
    }

    private fun setupRecyclerView(allTickets: List<Ticket>, rv: RecyclerView, tvEmpty: TextView) {
        val sdf = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.time

        val upcoming = allTickets.filter {
            try { val d = sdf.parse(it.date); d != null && (d.after(today) || it.date == sdf.format(today)) } catch (e: Exception) { true }
        }.sortedBy { it.date }

        val past = allTickets.filter {
            try { val d = sdf.parse(it.date); d != null && d.before(today) && it.date != sdf.format(today) } catch (e: Exception) { false }
        }.sortedByDescending { it.date }

        val sortedList = (upcoming + past).toMutableList()

        if (sortedList.isEmpty()) {
            tvEmpty.visibility = View.VISIBLE
            rv.visibility = View.GONE
        } else {
            tvEmpty.visibility = View.GONE
            rv.visibility = View.VISIBLE
            rv.layoutManager = LinearLayoutManager(this)
            rv.adapter = TicketsAdapter(sortedList) { position ->
                showCancelDialog(sortedList, position, rv, tvEmpty)
            }
        }
    }

    private fun copyImageToInternalStorage(uri: Uri): Uri? {
        return try {
            val inputStream = contentResolver.openInputStream(uri)
            val file = File(filesDir, "${currentUserEmail}_avatar.jpg")
            val outputStream = FileOutputStream(file)
            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()
            Uri.fromFile(file)
        } catch (e: Exception) { null }
    }

    private fun saveAvatarToDb(path: String) {
        lifecycleScope.launch(Dispatchers.IO) { db.appDao().updateAvatarPath(currentUserEmail, path) }
    }

    private fun showEditNameDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_cancel_confirm, null)
        val dialog = AlertDialog.Builder(this).setView(dialogView).create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogView.findViewById<TextView>(R.id.dialogTitle).text = "Введите ваше имя"
        val input = EditText(this).apply {
            hint = "Ваше имя"; setSingleLine(true); setTextColor(Color.BLACK)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                setMargins(60, 20, 60, 40)
            }
        }
        (dialogView as LinearLayout).addView(input, 1)

        dialogView.findViewById<Button>(R.id.btnNo).setOnClickListener { dialog.dismiss() }
        dialogView.findViewById<Button>(R.id.btnYes).setOnClickListener {
            val newName = input.text.toString().trim()
            lifecycleScope.launch(Dispatchers.IO) {
                db.appDao().updateUserName(currentUserEmail, if (newName.isEmpty()) null else newName)
                withContext(Dispatchers.Main) {
                    tvName.text = if (newName.isEmpty()) "Имя" else newName
                    dialog.dismiss()
                }
            }
        }
        dialog.show()
    }

    private fun showCancelDialog(tickets: MutableList<Ticket>, position: Int, rv: RecyclerView, empty: TextView) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_cancel_confirm, null)
        val dialog = AlertDialog.Builder(this).setView(dialogView).create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val title = dialogView.findViewById<TextView>(R.id.dialogTitle)
        val ticket = tickets[position]

        // Проверка даты для текста в диалоге
        val sdf = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        val today = Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }.time
        val isPast = try { val d = sdf.parse(ticket.date); d != null && d.before(today) } catch (e: Exception) { false }

        title.text = if (isPast) "Удалить поездку из истории?" else "Отменить этот заказ?"

        dialogView.findViewById<Button>(R.id.btnNo).setOnClickListener { dialog.dismiss() }
        dialogView.findViewById<Button>(R.id.btnYes).setOnClickListener {
            lifecycleScope.launch(Dispatchers.IO) {
                db.appDao().deleteTicket(ticket)
                withContext(Dispatchers.Main) {
                    tickets.removeAt(position)
                    rv.adapter?.notifyItemRemoved(position)
                    rv.adapter?.notifyItemRangeChanged(position, tickets.size)
                    if (tickets.isEmpty()) { empty.visibility = View.VISIBLE; rv.visibility = View.GONE }
                    dialog.dismiss()
                }
            }
        }
        dialog.show()
    }

    private fun showLogoutDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_cancel_confirm, null)
        val dialog = AlertDialog.Builder(this).setView(dialogView).create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialogView.findViewById<TextView>(R.id.dialogTitle).text = "Выйти из профиля?"
        dialogView.findViewById<Button>(R.id.btnNo).setOnClickListener { dialog.dismiss() }
        dialogView.findViewById<Button>(R.id.btnYes).setOnClickListener {
            getSharedPreferences("UserPrefs", MODE_PRIVATE).edit().remove("CURRENT_USER_EMAIL").apply()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
        dialog.show()
    }
}
