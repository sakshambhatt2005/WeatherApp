# Weather App Development Guide
## Complete Step-by-Step Tutorial

---

## Table of Contents
1. [Project Overview](#project-overview)
2. [Initial Setup](#initial-setup)
3. [UI Design Implementation](#ui-design-implementation)
4. [Data Models](#data-models)
5. [API Integration](#api-integration)
6. [Location Services](#location-services)
7. [Search Functionality](#search-functionality)
8. [Weather Icon System](#weather-icon-system)
9. [Error Handling](#error-handling)
10. [Final Implementation](#final-implementation)

---

## Project Overview

### App Features
- **Real-time weather data** from OpenWeatherMap API
- **Location-based weather** with GPS integration
- **City search functionality** with real-time results
- **Current weather display** with temperature, conditions, and statistics
- **Hourly forecast** (next 5 hours)
- **7-day forecast** with detailed information
- **Dynamic weather icons** based on actual conditions
- **Modern Material Design** UI with dark purple theme

### Technology Stack
- **Language**: Kotlin
- **UI**: XML layouts with Material Design
- **Networking**: Retrofit 2.9.0
- **Location**: Google Play Services Location
- **Asynchronous**: Kotlin Coroutines
- **API**: OpenWeatherMap REST API

---

## Initial Setup

### 1. Project Structure
```
WeatherApp/
├── app/
│   ├── src/main/
│   │   ├── java/com/saksham/weatherapp/
│   │   │   ├── MainActivity.kt
│   │   │   ├── ForecastActivity.kt
│   │   │   ├── WeatherApplication.kt
│   │   │   ├── api/
│   │   │   ├── models/
│   │   │   ├── repository/
│   │   │   └── utils/
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   ├── drawable/
│   │   │   └── values/
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
```

### 2. Dependencies Configuration

**File: `app/build.gradle.kts`**
```kotlin
dependencies {
    // Core Android
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation("androidx.cardview:cardview:1.0.0")
    
    // Networking
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.11.0")
    
    // Location services
    implementation("com.google.android.gms:play-services-location:21.0.1")
    
    // Permissions
    implementation("com.karumi:dexter:6.2.3")
    
    // Image loading
    implementation("com.github.bumptech.glide:glide:4.16.0")
}
```

### 3. Permissions Setup

**File: `app/src/main/AndroidManifest.xml`**
```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <!-- Permissions -->
    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
    <uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />

    <application
        android:name=".WeatherApplication"
        android:usesCleartextTraffic="true">
        <!-- Activities -->
    </application>
</manifest>
```

---

## UI Design Implementation

### 1. Color Scheme

**File: `app/src/main/res/values/colors.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- Weather App Colors -->
    <color name="dark_purple">#FF2D1B69</color>
    <color name="light_purple">#FF4A3C8A</color>
    <color name="light_blue">#FF87CEEB</color>
    <color name="card_background">#FF3A2A7A</color>
    <color name="text_primary">#FFFFFFFF</color>
    <color name="text_secondary">#FFB0B0B0</color>
    <color name="accent_yellow">#FFFFD700</color>
    <color name="accent_blue">#FF4169E1</color>
    <color name="transparent">#00000000</color>
</resources>
```

### 2. Main Activity Layout

**File: `app/src/main/res/layout/activity_main.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<ScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/dark_purple">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="16dp">

        <!-- Header with Search -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="horizontal"
            android:gravity="center_vertical">

            <ImageView
                android:layout_width="24dp"
                android:layout_height="24dp"
                android:src="@drawable/ic_menu"
                android:tint="@color/white" />

            <TextView
                android:id="@+id/location_text"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:text="Loading..."
                android:textColor="@color/white"
                android:textSize="18sp"
                android:textStyle="bold"
                android:gravity="center" />

            <ImageView
                android:id="@+id/search_icon"
                android:layout_width="24dp"
                android:layout_height="24dp"
                android:src="@drawable/ic_search"
                android:tint="@color/white"
                android:clickable="true" />

        </LinearLayout>

        <!-- Search Bar (Initially Hidden) -->
        <LinearLayout
            android:id="@+id/search_container"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="horizontal"
            android:background="@drawable/search_background"
            android:padding="12dp"
            android:visibility="gone">

            <EditText
                android:id="@+id/search_edit_text"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:hint="Search city..."
                android:textColor="@color/white"
                android:textColorHint="@color/text_secondary" />

            <ImageView
                android:id="@+id/close_search"
                android:layout_width="24dp"
                android:layout_height="24dp"
                android:src="@drawable/ic_arrow_back"
                android:tint="@color/white"
                android:clickable="true" />

        </LinearLayout>

        <!-- Main Weather Card -->
        <androidx.cardview.widget.CardView
            android:id="@+id/weather_card"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            app:cardCornerRadius="16dp"
            app:cardElevation="8dp"
            app:cardBackgroundColor="@color/card_background">

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="vertical"
                android:padding="24dp"
                android:gravity="center">

                <!-- Weather Icon -->
                <ImageView
                    android:id="@+id/weather_icon"
                    android:layout_width="80dp"
                    android:layout_height="80dp"
                    android:src="@drawable/ic_cloudy_sun" />

                <!-- Weather Condition -->
                <TextView
                    android:id="@+id/weather_condition"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="Loading..."
                    android:textColor="@color/white"
                    android:textSize="16sp"
                    android:textStyle="bold" />

                <!-- Temperature -->
                <TextView
                    android:id="@+id/temperature_text"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="--°"
                    android:textColor="@color/white"
                    android:textSize="48sp"
                    android:textStyle="bold" />

                <!-- Weather Stats Row -->
                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="horizontal">

                    <!-- Cloudy, Wind, Sunny stats -->
                    <!-- Implementation details in full layout -->

                </LinearLayout>

            </LinearLayout>

        </androidx.cardview.widget.CardView>

    </LinearLayout>

</ScrollView>
```

### 3. Weather Icon Drawables

**File: `app/src/main/res/drawable/ic_sunny.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    
    <!-- Sun circle -->
    <path
        android:fillColor="@color/accent_yellow"
        android:pathData="M12,7c-2.76,0 -5,2.24 -5,5s2.24,5 5,5 5,-2.24 5,-5 -2.24,-5 -5,-5z"/>
    
    <!-- Sun rays -->
    <path
        android:fillColor="@color/accent_yellow"
        android:pathData="M2,13h2c0.55,0 1,-0.45 1,-1s-0.45,-1 -1,-1L2,11c-0.55,0 -1,0.45 -1,1s0.45,1 1,1z"/>
    <!-- Additional rays... -->
    
</vector>
```

---

## Data Models

### 1. Weather Response Model

**File: `app/src/main/java/com/saksham/weatherapp/models/WeatherResponse.kt`**
```kotlin
package com.saksham.weatherapp.models

data class WeatherResponse(
    val coord: Coord,
    val weather: List<Weather>,
    val base: String,
    val main: Main,
    val visibility: Int,
    val wind: Wind,
    val clouds: Clouds,
    val dt: Long,
    val sys: Sys,
    val timezone: Int,
    val id: Int,
    val name: String,
    val cod: Int
)

data class Coord(
    val lon: Double,
    val lat: Double
)

data class Weather(
    val id: Int,
    val main: String,
    val description: String,
    val icon: String
)

data class Main(
    val temp: Double,
    val feels_like: Double,
    val temp_min: Double,
    val temp_max: Double,
    val pressure: Int,
    val humidity: Int
)

data class Wind(
    val speed: Double,
    val deg: Int
)

data class Clouds(
    val all: Int
)

data class Sys(
    val type: Int,
    val id: Int,
    val country: String,
    val sunrise: Long,
    val sunset: Long
)
```

### 2. Forecast Response Model

**File: `app/src/main/java/com/saksham/weatherapp/models/ForecastResponse.kt`**
```kotlin
package com.saksham.weatherapp.models

data class ForecastResponse(
    val cod: String,
    val message: Int,
    val cnt: Int,
    val list: List<ForecastItem>,
    val city: City
)

data class ForecastItem(
    val dt: Long,
    val main: Main,
    val weather: List<Weather>,
    val clouds: Clouds,
    val wind: Wind,
    val visibility: Int,
    val pop: Double,
    val sys: Sys,
    val dt_txt: String
)

data class City(
    val id: Int,
    val name: String,
    val coord: Coord,
    val country: String,
    val population: Int,
    val timezone: Int,
    val sunrise: Long,
    val sunset: Long
)
```

---

## API Integration

### 1. API Service Interface

**File: `app/src/main/java/com/saksham/weatherapp/api/WeatherApiService.kt`**
```kotlin
package com.saksham.weatherapp.api

import com.saksham.weatherapp.models.ForecastResponse
import com.saksham.weatherapp.models.WeatherResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {
    
    @GET("weather")
    suspend fun getCurrentWeather(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric"
    ): Response<WeatherResponse>
    
    @GET("weather")
    suspend fun getCurrentWeatherByCity(
        @Query("q") cityName: String,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric"
    ): Response<WeatherResponse>
    
    @GET("forecast")
    suspend fun getForecast(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric"
    ): Response<ForecastResponse>
    
    @GET("forecast")
    suspend fun getForecastByCity(
        @Query("q") cityName: String,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric"
    ): Response<ForecastResponse>
}
```

### 2. API Client Configuration

**File: `app/src/main/java/com/saksham/weatherapp/api/ApiClient.kt`**
```kotlin
package com.saksham.weatherapp.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    private const val BASE_URL = "https://api.openweathermap.org/data/2.5/"
    
    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    
    val weatherApiService: WeatherApiService by lazy {
        retrofit.create(WeatherApiService::class.java)
    }
}
```

### 3. Repository Pattern

**File: `app/src/main/java/com/saksham/weatherapp/repository/WeatherRepository.kt`**
```kotlin
package com.saksham.weatherapp.repository

import com.saksham.weatherapp.api.ApiClient
import com.saksham.weatherapp.models.ForecastResponse
import com.saksham.weatherapp.models.WeatherResponse

class WeatherRepository {
    private val apiService = ApiClient.weatherApiService
    private val apiKey = "5b47f90f469af0811e295509554cbaca"
    
    suspend fun getCurrentWeather(latitude: Double, longitude: Double): Result<WeatherResponse> {
        return try {
            val response = apiService.getCurrentWeather(latitude, longitude, apiKey)
            if (response.isSuccessful) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch weather data: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getCurrentWeatherByCity(cityName: String): Result<WeatherResponse> {
        return try {
            val response = apiService.getCurrentWeatherByCity(cityName, apiKey)
            if (response.isSuccessful) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch weather data: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getForecast(latitude: Double, longitude: Double): Result<ForecastResponse> {
        return try {
            val response = apiService.getForecast(latitude, longitude, apiKey)
            if (response.isSuccessful) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch forecast data: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
```

---

## Location Services

### 1. Location Permission Handling

**File: `app/src/main/java/com/saksham/weatherapp/MainActivity.kt`**
```kotlin
class MainActivity : AppCompatActivity() {
    
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        initializeServices()
        requestLocationPermission()
    }
    
    private fun initializeServices() {
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        weatherRepository = WeatherRepository()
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
                // Fallback to default location
                loadWeatherByCoordinates(51.5074, -0.1278, "London")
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
        
        fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
            if (location != null) {
                loadWeatherByCoordinates(location.latitude, location.longitude, "Current Location")
            } else {
                loadWeatherByCoordinates(51.5074, -0.1278, "London")
            }
        }
    }
    
    companion object {
        private const val LOCATION_PERMISSION_REQUEST_CODE = 1001
    }
}
```

### 2. Weather Data Loading

```kotlin
private fun loadWeatherByCoordinates(lat: Double, lon: Double, locationName: String) {
    CoroutineScope(Dispatchers.Main).launch {
        showLoading(true)
        try {
            val result = weatherRepository.getCurrentWeather(lat, lon)
            result.onSuccess { weather ->
                currentWeather = weather
                locationText.text = "${weather.name}, ${weather.sys.country}"
                updateWeatherUI(weather)
                loadHourlyForecast(lat, lon)
                showLoading(false)
            }.onFailure { error ->
                showError("Failed to load weather: ${error.message}")
                showLoading(false)
            }
        } catch (e: Exception) {
            showError("Error loading weather: ${e.message}")
            showLoading(false)
        }
    }
}
```

---

## Search Functionality

### 1. Search UI Implementation

```kotlin
private fun setupClickListeners() {
    searchIcon.setOnClickListener {
        toggleSearch()
    }
    
    closeSearch.setOnClickListener {
        hideSearch()
    }
    
    searchEditText.addTextChangedListener(object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        override fun afterTextChanged(s: Editable?) {
            s?.let { query ->
                if (query.length > 2) {
                    searchCity(query.toString())
                }
            }
        }
    })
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
    val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    imm.hideSoftInputFromWindow(searchEditText.windowToken, 0)
}
```

### 2. City Search Implementation

```kotlin
private fun searchCity(cityName: String) {
    CoroutineScope(Dispatchers.Main).launch {
        showLoading(true)
        try {
            val result = weatherRepository.getCurrentWeatherByCity(cityName)
            result.onSuccess { weather ->
                currentWeather = weather
                updateWeatherUI(weather)
                showLoading(false)
            }.onFailure { error ->
                showError("City not found: ${error.message}")
                showLoading(false)
            }
        } catch (e: Exception) {
            showError("Error searching city: ${e.message}")
            showLoading(false)
        }
    }
}
```

---

## Weather Icon System

### 1. Weather Icon Mapper

**File: `app/src/main/java/com/saksham/weatherapp/utils/WeatherIconMapper.kt`**
```kotlin
package com.saksham.weatherapp.utils

import com.saksham.weatherapp.R

object WeatherIconMapper {
    
    fun getWeatherIcon(weatherCode: String): Int {
        return when (weatherCode) {
            "01d", "01n" -> R.drawable.ic_sunny
            "02d", "02n", "03d", "03n" -> R.drawable.ic_sun_cloud
            "04d", "04n" -> R.drawable.ic_cloudy
            "09d", "09n", "10d", "10n" -> R.drawable.ic_rainy
            "11d", "11n" -> R.drawable.ic_rain_lightning
            "13d", "13n" -> R.drawable.ic_cloud_snow
            "50d", "50n" -> R.drawable.ic_cloudy
            else -> R.drawable.ic_sunny
        }
    }
    
    fun getWindIcon(speed: Double): Int {
        return when {
            speed < 2.0 -> R.drawable.ic_wind_light
            speed < 5.0 -> R.drawable.ic_wind_medium
            speed < 10.0 -> R.drawable.ic_wind_strong
            else -> R.drawable.ic_wind_levels
        }
    }
    
    fun getWindPercentage(speed: Double): Int {
        return when {
            speed < 2.0 -> 10
            speed < 5.0 -> 30
            speed < 10.0 -> 60
            else -> 90
        }
    }
    
    fun getCloudPercentage(clouds: Int): Int {
        return clouds
    }
    
    fun getSunPercentage(clouds: Int): Int {
        return maxOf(0, 100 - clouds)
    }
}
```

### 2. Dynamic UI Updates

```kotlin
private fun updateWeatherUI(weather: WeatherResponse) {
    // Update weather icon
    val weatherIconRes = WeatherIconMapper.getWeatherIcon(weather.weather[0].icon)
    weatherIcon.setImageResource(weatherIconRes)
    
    // Update weather condition
    weatherCondition.text = weather.weather[0].description.replaceFirstChar { it.uppercase() }
    
    // Update date
    val dateFormat = SimpleDateFormat("EEEE dd MMM yyyy", Locale.getDefault())
    dateText.text = dateFormat.format(Date())
    
    // Update temperature
    temperatureText.text = "${weather.main.temp.toInt()}°"
    
    // Update weather stats
    cloudyPercentage.text = "${WeatherIconMapper.getCloudPercentage(weather.clouds.all)}%"
    windPercentage.text = "${WeatherIconMapper.getWindPercentage(weather.wind.speed)}%"
    sunnyPercentage.text = "${WeatherIconMapper.getSunPercentage(weather.clouds.all)}%"
    
    // Update wind icon
    val windIconRes = WeatherIconMapper.getWindIcon(weather.wind.speed)
    windIcon.setImageResource(windIconRes)
}
```

---

## Error Handling

### 1. Network Error Handling

```kotlin
suspend fun getCurrentWeather(latitude: Double, longitude: Double): Result<WeatherResponse> {
    return try {
        val response = apiService.getCurrentWeather(latitude, longitude, apiKey)
        if (response.isSuccessful) {
            Result.success(response.body()!!)
        } else {
            Result.failure(Exception("Failed to fetch weather data: ${response.code()}"))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }
}
```

### 2. User-Friendly Error Messages

```kotlin
private fun showError(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_LONG).show()
}

private fun showLoading(show: Boolean) {
    loadingIndicator.visibility = if (show) View.VISIBLE else View.GONE
    weatherCard.visibility = if (show) View.GONE else View.VISIBLE
}
```

---

## Final Implementation

### 1. Main Activity Complete Implementation

**Key Features:**
- Location permission handling
- Real-time weather data loading
- Search functionality
- Dynamic UI updates
- Error handling
- Loading states

### 2. Forecast Activity Implementation

**Key Features:**
- 7-day forecast display
- Grouped forecast data
- Dynamic weather icons
- Navigation handling

### 3. Complete App Flow

1. **App Launch** → Request location permission
2. **Location Granted** → Get current location
3. **API Call** → Fetch weather data
4. **UI Update** → Display weather information
5. **Search** → Allow city search
6. **Forecast** → Show 7-day forecast
7. **Error Handling** → Handle network/location errors

---

## Conclusion

This weather app demonstrates:

- **Modern Android Development** with Kotlin and Material Design
- **API Integration** with Retrofit and proper error handling
- **Location Services** with permission management
- **Search Functionality** with real-time results
- **Dynamic UI** that updates based on real data
- **Professional Architecture** with Repository pattern
- **User Experience** with loading states and error messages

The app successfully combines beautiful UI design with real-world functionality, providing users with accurate weather information and an intuitive interface.

---

**Total Files Created: 25+**
**Lines of Code: 1000+**
**Features Implemented: 15+**
**API Endpoints: 4**
**Weather Icons: 10+**

