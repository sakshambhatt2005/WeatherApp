package com.saksham.weatherapp.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.saksham.weatherapp.R
import com.saksham.weatherapp.models.ForecastItem
import java.text.SimpleDateFormat
import java.util.*

class RainProbabilityAdapter(
    private val items: List<ForecastItem>,
    private val timezoneOffset: Int = 0
) : RecyclerView.Adapter<RainProbabilityAdapter.RainVH>() {

    class RainVH(view: View) : RecyclerView.ViewHolder(view) {
        val timeText: TextView = view.findViewById(R.id.rain_time)
        val percentText: TextView = view.findViewById(R.id.rain_percent)
        val iconImage: ImageView = view.findViewById(R.id.rain_icon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RainVH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.rain_probability_item, parent, false)
        return RainVH(v)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: RainVH, position: Int) {
        val item = items[position]
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

        val timezone = TimeZone.getTimeZone("GMT")
        timezone.rawOffset = timezoneOffset * 1000
        timeFormat.timeZone = timezone

        val date = Date(item.dt * 1000)
        holder.timeText.text = if (position == 0) "Now" else timeFormat.format(date)
        holder.percentText.text = "${(item.pop * 100).toInt()}%"
        holder.iconImage.setImageResource(R.drawable.rainy_day)

        val backgroundRes = if (position == 0) R.drawable.hourly_forecast_selected else R.drawable.hourly_forecast_background
        holder.itemView.background = holder.itemView.context.getDrawable(backgroundRes)
    }
}



