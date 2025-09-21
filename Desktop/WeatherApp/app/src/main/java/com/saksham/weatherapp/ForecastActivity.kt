package com.saksham.weatherapp

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.saksham.weatherapp.models.ForecastResponse
import com.saksham.weatherapp.repository.WeatherRepository
import com.saksham.weatherapp.utils.WeatherIconMapper
import kotlinx.coroutines.*
import java.text.SimpleDateFormat
import java.util.*

class ForecastActivity : AppCompatActivity() {
    
    private lateinit var weatherRepository: WeatherRepository
    private lateinit var loadingIndicator: ProgressBar
    private lateinit var forecastContainer: LinearLayout
    private lateinit var highlightedDayCard: androidx.cardview.widget.CardView
    private lateinit var highlightedDayText: TextView
    private lateinit var highlightedDayIcon: ImageView
    private lateinit var highlightedDayTemps: LinearLayout
    private lateinit var highlightedDayLocation: TextView
    
    private var cityName: String? = null
    private var lat: Double = 0.0
    private var lon: Double = 0.0
    private var forecast: ForecastResponse? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forecast)
        
        enableEdgeToEdge()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        
        initializeViews()
        setupClickListeners()
        initializeServices()
        
        // Get data from intent
        cityName = intent.getStringExtra("city_name")
        lat = intent.getDoubleExtra("lat", 0.0)
        lon = intent.getDoubleExtra("lon", 0.0)
        
        if (lat != 0.0 && lon != 0.0) {
            loadForecastData()
        } else {
            // Fallback to default location
            loadForecastData(51.5074, -0.1278)
        }
    }
    
    private fun initializeViews() {
        loadingIndicator = findViewById(R.id.loading_indicator)
        forecastContainer = findViewById(R.id.forecast_container)
        highlightedDayCard = findViewById(R.id.highlighted_day_card)
        highlightedDayCard.visibility = View.GONE
        // The following are no longer used but kept to avoid layout refactor
        highlightedDayText = findViewById(R.id.highlighted_day_text)
        highlightedDayIcon = findViewById(R.id.highlighted_day_icon)
        highlightedDayTemps = findViewById(R.id.highlighted_day_temps)
        highlightedDayLocation = findViewById(R.id.highlighted_day_location)
    }
    
    private fun setupClickListeners() {
        val backButton = findViewById<ImageView>(R.id.back_button)
        backButton?.setOnClickListener {
            finish()
        }
    }
    
    private fun initializeServices() {
        weatherRepository = WeatherRepository()
    }
    
    private fun loadForecastData(lat: Double = this.lat, lon: Double = this.lon) {
        CoroutineScope(Dispatchers.Main).launch {
            showLoading(true)
            try {
                val result = weatherRepository.getForecast(lat, lon)
                result.onSuccess { forecastData ->
                    forecast = forecastData
                    updateForecastUI(forecastData)
                    showLoading(false)
                }.onFailure { error ->
                    showError("Failed to load forecast: ${error.message}")
                    showLoading(false)
                }
            } catch (e: Exception) {
                showError("Error loading forecast: ${e.message}")
                showLoading(false)
            }
        }
    }
    
    private fun updateForecastUI(forecast: ForecastResponse) {
        // Update location
        val locationText = findViewById<TextView>(R.id.location_text)
        locationText?.text = "${forecast.city.name}, ${forecast.city.country}"
        
        // Group forecast by day
        val dailyForecasts = groupForecastByDay(forecast.list)
        
        // Hide old highlighted card; we'll use only the new cards list
        highlightedDayCard.visibility = View.GONE
        
        // Update daily forecast list (show multiple cards including today)
        updateDailyForecastList(dailyForecasts)
    }
    
    private fun groupForecastByDay(forecastList: List<com.saksham.weatherapp.models.ForecastItem>): List<List<com.saksham.weatherapp.models.ForecastItem>> {
        val grouped = mutableMapOf<String, MutableList<com.saksham.weatherapp.models.ForecastItem>>()
        
        // Create timezone-aware date formatter
        val timezone = TimeZone.getTimeZone("GMT")
        timezone.rawOffset = (forecast?.city?.timezone ?: 0) * 1000 // Convert seconds to milliseconds
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        dateFormat.timeZone = timezone
        
        forecastList.forEach { item ->
            val date = dateFormat.format(Date(item.dt * 1000))
            if (!grouped.containsKey(date)) {
                grouped[date] = mutableListOf()
            }
            grouped[date]?.add(item)
        }
        
        return grouped.values.toList()
    }
    
    private fun updateHighlightedDay(@Suppress("UNUSED_PARAMETER") todayForecast: List<com.saksham.weatherapp.models.ForecastItem>) { /* no-op: hidden */ }
    
    private fun updateDailyForecastList(dailyForecasts: List<List<com.saksham.weatherapp.models.ForecastItem>>) {
        forecastContainer.removeAllViews()
        dailyForecasts.forEach { dayForecast ->
            if (dayForecast.isNotEmpty()) {
                val card = createForecastCard(dayForecast)
                forecastContainer.addView(card)
            }
        }
    }
    
    private fun createForecastCard(dayForecast: List<com.saksham.weatherapp.models.ForecastItem>): View {
        val v = layoutInflater.inflate(R.layout.forecast_day_card, null)

        val card = v as androidx.cardview.widget.CardView
        val dayDate = v.findViewById<TextView>(R.id.day_date)
        val generalWeather = v.findViewById<TextView>(R.id.general_weather)
        val icon = v.findViewById<ImageView>(R.id.day_icon)
        val detailTemp = v.findViewById<TextView>(R.id.detail_temp)
        val detailPop = v.findViewById<TextView>(R.id.detail_pop)

        val firstItem = dayForecast[0]

        val dayFormat = SimpleDateFormat("EEE, dd MMM", Locale.getDefault())
        val timezone = TimeZone.getTimeZone("GMT")
        timezone.rawOffset = (forecast?.city?.timezone ?: 0) * 1000
        dayFormat.timeZone = timezone
        dayDate.text = dayFormat.format(Date(firstItem.dt * 1000))

        val general = firstItem.weather[0].main
        generalWeather.text = general

        val iconRes = WeatherIconMapper.getWeatherIcon(firstItem.weather[0].icon)
        icon.setImageResource(iconRes)

        val min = dayForecast.minOf { it.main.temp_min }.toInt()
        val max = dayForecast.maxOf { it.main.temp_max }.toInt()
        detailTemp.text = "$max°/$min°"
        detailPop.text = "${(dayForecast.maxOf { it.pop } * 100).toInt()}% rain"

        // Color code card based on general weather
        val bgColor = when (general.lowercase(Locale.getDefault())) {
            "clear" -> R.color.light_blue
            "clouds" -> R.color.card_background
            "rain" -> R.color.dark_purple
            "thunderstorm" -> R.color.dark_purple
            "snow" -> R.color.card_background
            else -> R.color.card_background
        }
        card.setCardBackgroundColor(getColor(bgColor))

        return v
    }
    
    private fun showLoading(show: Boolean) {
        loadingIndicator.visibility = if (show) View.VISIBLE else View.GONE
        // Keep the old highlighted card hidden permanently
        highlightedDayCard.visibility = View.GONE
        forecastContainer.visibility = if (show) View.GONE else View.VISIBLE
    }
    
    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}
