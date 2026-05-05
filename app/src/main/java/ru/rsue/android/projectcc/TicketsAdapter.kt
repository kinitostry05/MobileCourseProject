package ru.rsue.android.projectcc

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class TicketsAdapter(
    private var tickets: MutableList<Ticket>,
    private val onCancelClick: (Int) -> Unit
) : RecyclerView.Adapter<TicketsAdapter.TicketViewHolder>() {

    class TicketViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvFrom: TextView = view.findViewById(R.id.tvCardFrom)
        val tvTo: TextView = view.findViewById(R.id.tvCardTo)
        val tvDate: TextView = view.findViewById(R.id.tvCardDate)
        val tvCount: TextView = view.findViewById(R.id.tvCardCount)
        val btnCancel: Button = view.findViewById(R.id.btnCancelTicket)
        // Добавляем крестик для удаления истории
        val btnDeleteHistory: ImageView = view.findViewById(R.id.btnDeleteHistory)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TicketViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_ticket_card, parent, false)
        return TicketViewHolder(view)
    }

    override fun onBindViewHolder(holder: TicketViewHolder, position: Int) {
        val ticket = tickets[position]

        val sdf = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.time

        val isPast = try {
            val ticketDate = sdf.parse(ticket.date)
            ticketDate != null && ticketDate.before(today)
        } catch (e: Exception) {
            false
        }

        holder.tvFrom.text = "Откуда: ${ticket.fromCity}"
        holder.tvTo.text = "Куда: ${ticket.toCity}"
        holder.tvCount.text = "Билеты: ${ticket.count}"

        if (isPast) {
            // ДЛЯ ПРОШЕДШИХ: тусклый вид, крестик виден, кнопка скрыта
            holder.itemView.alpha = 0.5f
            holder.btnCancel.visibility = View.GONE
            holder.btnDeleteHistory.visibility = View.VISIBLE
            holder.tvDate.text = "Дата: ${ticket.date} (Завершен)"
        } else {
            // ДЛЯ ПРЕДСТОЯЩИХ: яркий вид, кнопка видна, крестик скрыт
            holder.itemView.alpha = 1.0f
            holder.btnCancel.visibility = View.VISIBLE
            holder.btnDeleteHistory.visibility = View.GONE
            holder.tvDate.text = "Дата: ${ticket.date} в ${ticket.time}"
        }

        // Общий обработчик для кнопки и крестика
        val commonClickListener = View.OnClickListener {
            onCancelClick(holder.adapterPosition)
        }

        holder.btnCancel.setOnClickListener(commonClickListener)
        holder.btnDeleteHistory.setOnClickListener(commonClickListener)
    }

    override fun getItemCount() = tickets.size
}
