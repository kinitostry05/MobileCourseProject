package ru.rsue.android.projectcc // проверь свой пакет!

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

data class City(val name: String, val imageRes: Int)

class CityAdapter(
    private val cities: List<City>,
    private val onCityClick: (String) -> Unit
) : RecyclerView.Adapter<CityAdapter.CityViewHolder>() {

    class CityViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cityName: TextView = view.findViewById(R.id.cityName)
        val cityImage: ImageView = view.findViewById(R.id.cityImage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CityViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_city, parent, false)
        return CityViewHolder(view)
    }

    override fun onBindViewHolder(holder: CityViewHolder, position: Int) {
        val currentCity = cities[position]
        holder.cityName.text = currentCity.name
        holder.cityImage.setImageResource(currentCity.imageRes)

        holder.itemView.setOnClickListener {
            onCityClick(currentCity.name)
        }
    }
    override fun getItemCount() = cities.size
}
