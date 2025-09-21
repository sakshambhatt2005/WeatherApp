package com.saksham.weatherapp.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.saksham.weatherapp.R
import com.saksham.weatherapp.models.ForecastItem
import com.saksham.weatherapp.utils.WeatherIconMapper
import java.text.SimpleDateFormat
import java.util.*

class HourlyAdapter(private val items: List<ForecastItem>, private val timezoneOffset: Int = 0) : RecyclerView.Adapter<HourlyAdapter.HourlyVH>() {

    class HourlyVH(view: View) : RecyclerView.ViewHolder(view) {
        val timeText: TextView = view.findViewById(R.id.hourly_time)
        val tempText: TextView = view.findViewById(R.id.hourly_temp)
        val iconImage: ImageView = view.findViewById(R.id.hourly_icon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HourlyVH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.hourly_forecast_item, parent, false)
        return HourlyVH(v)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: HourlyVH, position: Int) {
        val item = items[position]
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        
        // Create timezone-aware date
        val timezone = TimeZone.getTimeZone("GMT")
        timezone.rawOffset = timezoneOffset * 1000 // Convert seconds to milliseconds
        timeFormat.timeZone = timezone
        
        val date = Date(item.dt * 1000)
        holder.timeText.text = if (position == 0) "Now" else timeFormat.format(date)
        holder.tempText.text = "${item.main.temp.toInt()}°C"
        val iconRes = WeatherIconMapper.getWeatherIcon(item.weather[0].icon)
        holder.iconImage.setImageResource(iconRes)
        val backgroundRes = if (position == 0) R.drawable.hourly_forecast_selected else R.drawable.hourly_forecast_background
        holder.itemView.background = holder.itemView.context.getDrawable(backgroundRes)
    }
}
