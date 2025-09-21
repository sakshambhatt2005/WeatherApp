package com.saksham.weatherapp

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.saksham.weatherapp.models.ForecastResponse
import com.saksham.weatherapp.models.GeocodeResult
import com.saksham.weatherapp.models.WeatherResponse
import com.saksham.weatherapp.repository.WeatherRepository
import com.saksham.weatherapp.ui.HourlyAdapter
import com.saksham.weatherapp.ui.RainProbabilityAdapter
import com.saksham.weatherapp.utils.WeatherIconMapper
import kotlinx.coroutines.*
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {
    
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var weatherRepository: WeatherRepository
    
    // UI Elements
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var locationText: TextView
    private lateinit var searchIcon: ImageView
    private lateinit var searchContainer: LinearLayout
    private lateinit var searchEditText: AutoCompleteTextView
    private lateinit var closeSearch: ImageView
    private lateinit var loadingIndicator: ProgressBar
    private lateinit var weatherCard: androidx.cardview.widget.CardView
    private lateinit var nextWeekText: TextView
    private lateinit var hourlyRecycler: RecyclerView
    private lateinit var rainRecycler: RecyclerView
    
    // Weather UI Elements
    private lateinit var weatherIcon: ImageView
    private lateinit var weatherCondition: TextView
    private lateinit var dateText: TextView
    private lateinit var temperatureText: TextView
    private lateinit var cloudyIcon: ImageView
    private lateinit var cloudyPercentage: TextView
    private lateinit var windIcon: ImageView
    private lateinit var windPercentage: TextView
    private lateinit var sunnyIcon: ImageView
    private lateinit var sunnyPercentage: TextView
    
    private var isSearchVisible = false
    private var currentWeather: WeatherResponse? = null
    
    // Search debounce & suggestions
    private var geocodeJob: Job? = null
    private var latestSuggestions: List<GeocodeResult> = emptyList()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        enableEdgeToEdge()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        
        initializeViews()
        setupClickListeners()
        initializeServices()
        
        // Request location permission and load weather
        requestLocationPermission()
    }
    
    private fun initializeViews() {
        swipeRefresh = findViewById(R.id.swipe_refresh)
        swipeRefresh.setOnRefreshListener {
            // Reload current location
            getCurrentLocation()
        }
        locationText = findViewById(R.id.location_text)
        searchIcon = findViewById(R.id.search_icon)
        searchContainer = findViewById(R.id.search_container)
        searchEditText = findViewById(R.id.search_edit_text)
        closeSearch = findViewById(R.id.close_search)
        loadingIndicator = findViewById(R.id.loading_indicator)
        weatherCard = findViewById(R.id.weather_card)
        nextWeekText = findViewById(R.id.next_week_text)
        hourlyRecycler = findViewById(R.id.hourly_recycler)
        hourlyRecycler.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        rainRecycler = findViewById(R.id.rain_recycler)
        rainRecycler.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        
        // Weather UI elements
        weatherIcon = findViewById(R.id.weather_icon)
        weatherCondition = findViewById(R.id.weather_condition)
        dateText = findViewById(R.id.date_text)
        temperatureText = findViewById(R.id.temperature_text)
        cloudyIcon = findViewById(R.id.cloudy_icon)
        cloudyPercentage = findViewById(R.id.cloudy_percentage)
        windIcon = findViewById(R.id.wind_icon)
        windPercentage = findViewById(R.id.wind_percentage)
        sunnyIcon = findViewById(R.id.sunny_icon)
        sunnyPercentage = findViewById(R.id.sunny_percentage)
    }
    
    private fun setupClickListeners() {
        searchIcon.setOnClickListener {
            toggleSearch()
        }
        
        closeSearch.setOnClickListener {
            hideSearch()
        }
        
        searchEditText.threshold = 1
        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                s?.let { query ->
                    if (query.length > 1) {
                        debounceGeocode(query.toString())
                    }
                }
            }
        })

        searchEditText.setOnItemClickListener { _, _, position, _ ->
            if (position in latestSuggestions.indices) {
                val sel = latestSuggestions[position]
                searchEditText.clearFocus()
                // Dismiss dropdown immediately and hide the search UI
                searchEditText.dismissDropDown()
                hideSearch()
                loadWeatherByCoordinates(sel.lat, sel.lon, sel.name)
            }
        }
        
        nextWeekText.setOnClickListener {
            val intent = android.content.Intent(this, ForecastActivity::class.java)
            currentWeather?.let { weather ->
                intent.putExtra("city_name", weather.name)
                intent.putExtra("lat", weather.coord.lat)
                intent.putExtra("lon", weather.coord.lon)
            }
            startActivity(intent)
        }
    }
    
    private fun initializeServices() {
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        weatherRepository = WeatherRepository()
    }
    
    private fun toggleSearch() {
        isSearchVisible = !isSearchVisible
        if (isSearchVisible) {
            showSearch()
        } else {
            hideSearch()
        }
    }
    
    private fun showSearch() {
        searchContainer.visibility = View.VISIBLE
        searchEditText.requestFocus()
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showSoftInput(searchEditText, InputMethodManager.SHOW_IMPLICIT)
    }
    
    private fun hideSearch() {
        searchContainer.visibility = View.GONE
        searchEditText.text.clear()
        searchEditText.clearFocus()
        searchEditText.dismissDropDown() // Explicitly dismiss the dropdown
        // Cancel any pending geocode work and clear adapter to avoid late dropdown
        geocodeJob?.cancel()
        searchEditText.setAdapter(null)
        isSearchVisible = false
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(searchEditText.windowToken, 0)
    }

    // Debounced geocoding to provide suggestions without swapping screen data
    private fun debounceGeocode(query: String) {
        geocodeJob?.cancel()
        geocodeJob = CoroutineScope(Dispatchers.Main).launch {
            delay(350)
            val result = withContext(Dispatchers.IO) { weatherRepository.geocodeCity(query) }
            result.onSuccess { list ->
                // Only update suggestions if search UI is visible
                if (!isSearchVisible || searchContainer.visibility != View.VISIBLE) return@onSuccess
                latestSuggestions = list
                val labels = list.map { r ->
                    if (r.state.isNullOrBlank()) "${r.name}, ${r.country}" else "${r.name}, ${r.state}, ${r.country}"
                }
                val adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_dropdown_item_1line, labels)
                searchEditText.setAdapter(adapter)
                if (labels.isNotEmpty() && searchEditText.hasFocus()) searchEditText.showDropDown()
            }.onFailure {
                // ignore
            }
        }
    }
    
    private fun requestLocationPermission() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_REQUEST_CODE
            )
        } else {
            getCurrentLocation()
        }
    }
    
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getCurrentLocation()
            } else {
                loadWeatherByCoordinates(28.6139, 77.2090, "New Delhi")
            }
        }
    }
    
    private fun getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        
        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { location: Location? ->
                if (location != null) {
                    loadWeatherByCoordinates(location.latitude, location.longitude, "Current Location")
                } else {
                    fusedLocationClient.lastLocation.addOnSuccessListener { last: Location? ->
                        if (last != null) {
                            loadWeatherByCoordinates(last.latitude, last.longitude, "Current Location")
                        } else {
                            loadWeatherByCoordinates(28.6139, 77.2090, "New Delhi")
                        }
                    }
                }
            }
    }
    
    private fun loadWeatherByCoordinates(lat: Double, lon: Double, locationName: String) {
        CoroutineScope(Dispatchers.Main).launch {
            showLoading(true)
            try {
                val result = weatherRepository.getCurrentWeather(lat, lon)
                result.onSuccess { weather ->
                    currentWeather = weather
                    // Reverse geocode to ensure local city name
                    try {
                        val geocoder = Geocoder(this@MainActivity, Locale.getDefault())
                        val addr = geocoder.getFromLocation(lat, lon, 1)
                        val locality = addr?.firstOrNull()?.locality ?: weather.name
                        val countryCode = addr?.firstOrNull()?.countryCode ?: weather.sys.country
                        locationText.text = "$locality, $countryCode"
                    } catch (_: Exception) {
                        locationText.text = "${weather.name}, ${weather.sys.country}"
                    }
                    updateWeatherUI(weather)
                    loadHourlyForecast(lat, lon)
                    showLoading(false)
                    swipeRefresh.isRefreshing = false
                }.onFailure { error ->
                    showError("Failed to load weather: ${error.message}")
                    showLoading(false)
                    swipeRefresh.isRefreshing = false
                }
            } catch (e: Exception) {
                showError("Error loading weather: ${e.message}")
                showLoading(false)
                swipeRefresh.isRefreshing = false
            }
        }
    }
    
    private fun loadHourlyForecast(lat: Double, lon: Double) {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val result = weatherRepository.getForecast(lat, lon)
                result.onSuccess { forecast ->
                    updateHourlyForecast(forecast)
                }.onFailure { error ->
                    android.util.Log.e("ForecastError", error.message ?: "Unknown error")
                }
            } catch (e: Exception) {
                android.util.Log.e("ForecastError", e.message ?: "Unknown error")
            }
        }
    }
    
    private fun updateWeatherUI(weather: WeatherResponse) {
        val weatherIconRes = WeatherIconMapper.getWeatherIcon(weather.weather[0].icon)
        weatherIcon.setImageResource(weatherIconRes)
        weatherCondition.text = weather.weather[0].description.replaceFirstChar { it.uppercase() }
        val dateFormat = SimpleDateFormat("EEEE dd MMM yyyy", Locale.getDefault())
        dateText.text = dateFormat.format(Date())
        temperatureText.text = "${weather.main.temp.toInt()}°C"
        cloudyPercentage.text = "${WeatherIconMapper.getCloudPercentage(weather.clouds.all)}%"
        windPercentage.text = "${WeatherIconMapper.getWindPercentage(weather.wind.speed)}%"
        sunnyPercentage.text = "${WeatherIconMapper.getSunPercentage(weather.clouds.all)}%"
        val windIconRes = WeatherIconMapper.getWindIcon(weather.wind.speed)
        windIcon.setImageResource(windIconRes)
    }
    
    private fun updateHourlyForecast(forecast: ForecastResponse) {
        val hourlyItems = forecast.list.take(12)
        hourlyRecycler.adapter = HourlyAdapter(hourlyItems, forecast.city.timezone)
        rainRecycler.adapter = RainProbabilityAdapter(hourlyItems, forecast.city.timezone)
    }
    
    private fun showLoading(show: Boolean) {
        loadingIndicator.visibility = if (show) View.VISIBLE else View.GONE
        weatherCard.visibility = if (show) View.GONE else View.VISIBLE
    }
    
    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
    
    companion object {
        private const val LOCATION_PERMISSION_REQUEST_CODE = 1001
    }
}
