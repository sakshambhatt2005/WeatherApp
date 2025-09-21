# WeatherApp – Faculty Presentation Guide

## Step-by-Step: How the App Was Built

### 1) Project Setup and Dependencies
- Created an Android project with Kotlin, enabled Material Design components, and added required libraries (Retrofit, Gson, OkHttp logging, Google Location, Coroutines).

```kotlin
// app/build.gradle.kts (dependencies excerpt)
dependencies {
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.11.0")
    implementation("com.google.android.gms:play-services-location:21.0.1")
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
}
```

### 2) Permissions and Manifest
- Declared Internet and Location permissions; enabled app components.

```xml
<!-- app/src/main/AndroidManifest.xml (excerpt) -->
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
    <uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
</manifest>
```

### 3) API Client and Service
- Configured a Retrofit client and defined endpoints for current weather and forecast from OpenWeatherMap.

```kotlin
// app/src/main/java/com/saksham/weatherapp/api/ApiClient.kt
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

```kotlin
// app/src/main/java/com/saksham/weatherapp/api/WeatherApiService.kt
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

    @GET("forecast")
    suspend fun getForecast(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric"
    ): Response<ForecastResponse>
}
```

### 4) Data Models
- Mapped JSON responses into Kotlin data classes for type-safe parsing.

```kotlin
// app/src/main/java/com/saksham/weatherapp/models/WeatherResponse.kt (excerpt)
package com.saksham.weatherapp.models

data class WeatherResponse(
    val coord: Coord,
    val weather: List<Weather>,
    val main: Main,
    val wind: Wind,
    val clouds: Clouds,
    val sys: Sys,
    val timezone: Int,
    val name: String
)
```

```kotlin
// app/src/main/java/com/saksham/weatherapp/models/ForecastResponse.kt (excerpt)
package com.saksham.weatherapp.models

data class ForecastResponse(
    val list: List<ForecastItem>,
    val city: City
)
```

### 5) Repository Layer
- Isolated networking logic and API key usage, returning Kotlin `Result` for success/failure.

```kotlin
// app/src/main/java/com/saksham/weatherapp/repository/WeatherRepository.kt
package com.saksham.weatherapp.repository

import com.saksham.weatherapp.api.ApiClient
import com.saksham.weatherapp.models.ForecastResponse
import com.saksham.weatherapp.models.WeatherResponse

class WeatherRepository {
    private val apiService = ApiClient.weatherApiService
    private val apiKey = "<YOUR_API_KEY>"

    suspend fun getCurrentWeather(latitude: Double, longitude: Double): Result<WeatherResponse> =
        try {
            val response = apiService.getCurrentWeather(latitude, longitude, apiKey)
            if (response.isSuccessful) Result.success(response.body()!!) else Result.failure(Exception("Failed: ${response.code()}"))
        } catch (e: Exception) { Result.failure(e) }

    suspend fun getForecast(latitude: Double, longitude: Double): Result<ForecastResponse> =
        try {
            val response = apiService.getForecast(latitude, longitude, apiKey)
            if (response.isSuccessful) Result.success(response.body()!!) else Result.failure(Exception("Failed: ${response.code()}"))
        } catch (e: Exception) { Result.failure(e) }
}
```

### 6) Location Services and Permission Flow
- Requested runtime permission, used FusedLocationProviderClient for the current coordinates, with a default fallback.

```kotlin
// app/src/main/java/com/saksham/weatherapp/MainActivity.kt (permission + location excerpt)
override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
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
    if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) return
    fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
        .addOnSuccessListener { location ->
            if (location != null) {
                loadWeatherByCoordinates(location.latitude, location.longitude, "Current Location")
            } else {
                loadWeatherByCoordinates(28.6139, 77.2090, "New Delhi")
            }
        }
}
```

### 7) Loading Weather and Forecast
- Called repository methods with Coroutines, updated UI, and handled errors and loading states.

```kotlin
// app/src/main/java/com/saksham/weatherapp/MainActivity.kt (loading excerpt)
private fun loadWeatherByCoordinates(lat: Double, lon: Double, locationName: String) {
    CoroutineScope(Dispatchers.Main).launch {
        showLoading(true)
        try {
            val result = weatherRepository.getCurrentWeather(lat, lon)
            result.onSuccess { weather ->
                currentWeather = weather
                locationText.text = "${'$'}{weather.name}, ${'$'}{weather.sys.country}"
                updateWeatherUI(weather)
                loadHourlyForecast(lat, lon)
                showLoading(false)
                swipeRefresh.isRefreshing = false
            }.onFailure { error ->
                showError("Failed to load weather: ${'$'}{error.message}")
                showLoading(false)
                swipeRefresh.isRefreshing = false
            }
        } catch (e: Exception) {
            showError("Error loading weather: ${'$'}{e.message}")
            showLoading(false)
            swipeRefresh.isRefreshing = false
        }
    }
}
```

### 8) UI Updates and Icon Mapping
- Mapped weather codes to icons, formatted date/temperature, and updated stats like wind, clouds, sun.

```kotlin
// app/src/main/java/com/saksham/weatherapp/utils/WeatherIconMapper.kt (excerpt)
object WeatherIconMapper {
    fun getWeatherIcon(weatherCode: String): Int = when (weatherCode) {
        "01d", "01n" -> R.drawable.ic_sunny
        "02d", "02n", "03d", "03n" -> R.drawable.ic_sun_cloud
        "04d", "04n" -> R.drawable.ic_cloudy
        "09d", "09n", "10d", "10n" -> R.drawable.ic_rainy
        "11d", "11n" -> R.drawable.ic_rain_lightning
        "13d", "13n" -> R.drawable.ic_cloud_snow
        else -> R.drawable.ic_sunny
    }
}
```

```kotlin
// app/src/main/java/com/saksham/weatherapp/MainActivity.kt (UI update excerpt)
private fun updateWeatherUI(weather: WeatherResponse) {
    val iconRes = WeatherIconMapper.getWeatherIcon(weather.weather[0].icon)
    weatherIcon.setImageResource(iconRes)
    weatherCondition.text = weather.weather[0].description.replaceFirstChar { it.uppercase() }
    val dateFormat = SimpleDateFormat("EEEE dd MMM yyyy", Locale.getDefault())
    dateText.text = dateFormat.format(Date())
    temperatureText.text = "${'$'}{weather.main.temp.toInt()}°C"
}
```

### 9) Search with Debounced Geocoding
- Implemented live suggestions via a geocoding call; clicking a suggestion loads weather for that city’s coordinates.

```kotlin
// app/src/main/java/com/saksham/weatherapp/MainActivity.kt (debounce excerpt)
private var geocodeJob: Job? = null

private fun debounceGeocode(query: String) {
    geocodeJob?.cancel()
    geocodeJob = CoroutineScope(Dispatchers.Main).launch {
        delay(350)
        val result = withContext(Dispatchers.IO) { weatherRepository.geocodeCity(query) }
        result.onSuccess { list ->
            if (searchContainer.visibility != View.VISIBLE) return@onSuccess
            latestSuggestions = list
            val labels = list.map { r -> if (r.state.isNullOrBlank()) "${'$'}{r.name}, ${'$'}{r.country}" else "${'$'}{r.name}, ${'$'}{r.state}, ${'$'}{r.country}" }
            val adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_dropdown_item_1line, labels)
            searchEditText.setAdapter(adapter)
            if (labels.isNotEmpty() && searchEditText.hasFocus()) searchEditText.showDropDown()
        }
    }
}
```

### 10) Pull-to-Refresh and Loading States
- Used `SwipeRefreshLayout` and simple helpers to show/hide progress and content.

```kotlin
// app/src/main/java/com/saksham/weatherapp/MainActivity.kt (helpers)
private fun showLoading(show: Boolean) {
    loadingIndicator.visibility = if (show) View.VISIBLE else View.GONE
    weatherCard.visibility = if (show) View.GONE else View.VISIBLE
}

private fun showError(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_LONG).show()
}
```

---

## 20 Likely Faculty Questions with Answers

1) How were APIs implemented?
- Retrofit client + `WeatherApiService` interface for endpoints, parsed by Gson; requests triggered from `WeatherRepository`, results exposed as `Result` to UI.

2) How was the database implemented?
- This app does not persist data locally by default. For extension, Room can cache last results (entities for current weather and forecast with timestamps) to support offline access.

3) How is the API key managed?
- Kept in repository for simplicity; in production, store in `local.properties` or remote config and inject via `BuildConfig` to avoid committing secrets.

4) Which threading/asynchrony approach is used?
- Kotlin Coroutines on Main/IO dispatchers. Network and geocoding work run on IO; UI updates on Main.

5) How do you handle no-internet or server errors?
- Repository wraps responses in `Result`. Failures show a Toast with a readable message and keep the UI responsive.

6) How is location obtained?
- `FusedLocationProviderClient.getCurrentLocation` with runtime permission. If unavailable, a default city is used.

7) How are search suggestions implemented?
- Debounced geocoding call; suggestions shown in `AutoCompleteTextView`. Selecting an item loads weather for that coordinate.

8) What is the app architecture?
- Activity + Repository with clear separation of concerns; can be extended to MVVM with ViewModel and LiveData/Flow.

9) How is the UI updated on new data?
- After a successful fetch, `updateWeatherUI` binds values to views and adapters for hourly/rain lists.

10) How are weather icons chosen?
- `WeatherIconMapper` maps OpenWeather icon codes to vector drawables.

11) How do you handle configuration changes?
- Core state can be preserved via ViewModel; current implementation relies on quick re-fetch and simple Activity recreation.

12) How is the forecast displayed?
- After `getForecast`, adapters `HourlyAdapter` and `RainProbabilityAdapter` bind the first 12 entries for next hours.

13) How did you ensure responsiveness?
- Coroutines keep work off the main thread; loading indicators and pull-to-refresh keep UX smooth.

14) How are permissions handled?
- Runtime request; if denied, graceful fallback to default location, with search still available.

15) How is input validated in search?
- Debounce prevents excessive calls; empty/short queries ignored; selection handled safely with bounds checks.

16) How is time/date handled?
- `SimpleDateFormat` with device locale; forecast uses API timezone to format hours in adapters.

17) How would you add offline cache?
- Introduce Room entities + DAO, repository decides source (cache vs network) with freshness policy.

18) How are errors logged?
- Forecast errors logged using `Log.e`; user-facing errors via Toasts.

19) How is testing approached?
- Unit tests can target repository with mocked service; UI states verified with fake data; instrumentation for permission flows.

20) What improvements would you add next?
- ViewModel + Flow, Room cache, favorites, unit switch, theming, and background refresh with WorkManager.

---

## Deep Step-by-Step Walkthrough (From Dependencies to UI Details)

### A) Dependencies and Project Configuration
1. Create project (Kotlin, Minimum SDK per requirements), enable Material 3 where needed.
2. Add networking and utilities:
   - Retrofit + Gson for REST
   - OkHttp logging for debugging
   - Google Location for GPS
   - Coroutines for async
3. Sync Gradle and verify the project builds.

```kotlin
// app/build.gradle.kts (indicative)
dependencies {
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.11.0")
    implementation("com.google.android.gms:play-services-location:21.0.1")
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
}
```

### B) Manifest, Permissions, and App Theme
1. Internet + Location permissions declared in `AndroidManifest.xml`.
2. Optional: `android:usesCleartextTraffic="true"` only if hitting non-HTTPS during dev.
3. App theme defined in `values/themes.xml`, colors in `values/colors.xml`.

```xml
<!-- AndroidManifest (permissions excerpt) -->
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
```

### C) Designing Layouts Step-by-Step
1. Start with `activity_main.xml` container: `ScrollView` → vertical `LinearLayout`.
2. Header row with location text and a search icon.
3. Search bar `LinearLayout` hidden by default with `AutoCompleteTextView` or `EditText` and a close icon.
4. Main weather `CardView` holding icon, condition, temperature, and a small stats row.
5. Two horizontal `RecyclerView`s below for hourly temperature and rain probability (adapters bind data later).

```xml
<!-- activity_main.xml (high-level structure) -->
<ScrollView ...>
    <LinearLayout ...>
        <LinearLayout ...> <!-- Header with location + search icon -->
            <TextView android:id="@+id/location_text" ... />
            <ImageView android:id="@+id/search_icon" ... />
        </LinearLayout>

        <LinearLayout android:id="@+id/search_container" android:visibility="gone" ...>
            <AutoCompleteTextView android:id="@+id/search_edit_text" ... />
            <ImageView android:id="@+id/close_search" ... />
        </LinearLayout>

        <androidx.cardview.widget.CardView android:id="@+id/weather_card" ...>
            <LinearLayout ...>
                <ImageView android:id="@+id/weather_icon" ... />
                <TextView android:id="@+id/weather_condition" ... />
                <TextView android:id="@+id/temperature_text" ... />

                <!-- Stats row: cloudy, wind, sun percentages with icons -->
                <LinearLayout ...>
                    <!-- Three mini columns for cloudy/wind/sun percent + icon -->
                </LinearLayout>
            </LinearLayout>
        </androidx.cardview.widget.CardView>

        <TextView android:id="@+id/next_week_text" ... />
        <androidx.recyclerview.widget.RecyclerView android:id="@+id/hourly_recycler" ... />
        <androidx.recyclerview.widget.RecyclerView android:id="@+id/rain_recycler" ... />

        <ProgressBar android:id="@+id/loading_indicator" ... />
    </LinearLayout>
</ScrollView>
```

Tips:
- Use `layout_weight` to balance text and icons in header.
- Keep enough padding around cards for readability.
- Ensure `RecyclerView` has fixed height when horizontal.

### D) Drawables and Resources
- Vector icons for weather states (sunny, cloudy, rain, snow, wind levels).
- Shape background for search bar (rounded corners, semi-transparent background).
- Colors set in `colors.xml` and referenced throughout for consistency.

```xml
<!-- values/colors.xml (example) -->
<resources>
    <color name="dark_purple">#FF2D1B69</color>
    <color name="card_background">#FF3A2A7A</color>
    <color name="text_primary">#FFFFFFFF</color>
    <color name="text_secondary">#FFB0B0B0</color>
    <color name="accent_yellow">#FFFFD700</color>
</resources>
```

### E) Adapters for Horizontal Lists
- `HourlyAdapter`: binds time, icon, and temperature for next 12 entries.
- `RainProbabilityAdapter`: binds time and precipitation probability.
- Each adapter inflates a compact item layout with text + small icon.

```kotlin
// HourlyAdapter (conceptual skeleton)
class HourlyAdapter(private val items: List<ForecastItem>, private val timezone: Int) : RecyclerView.Adapter<HourlyViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HourlyViewHolder { /* inflate */ }
    override fun getItemCount(): Int = items.size
    override fun onBindViewHolder(holder: HourlyViewHolder, position: Int) { /* bind time, temp, icon */ }
}
```

### F) API Layer and Repository
- `ApiClient` configures Retrofit and Gson.
- `WeatherApiService` defines endpoints for current weather and forecast.
- `WeatherRepository` centralizes calls, applies the API key, and returns `Result<T>` so callers can handle success/failure uniformly.

```kotlin
suspend fun getCurrentWeather(latitude: Double, longitude: Double): Result<WeatherResponse> = try {
    val response = apiService.getCurrentWeather(latitude, longitude, apiKey)
    if (response.isSuccessful) Result.success(response.body()!!) else Result.failure(Exception("Failed: ${response.code()}"))
} catch (e: Exception) { Result.failure(e) }
```

### G) MainActivity Wiring
1. Initialize services and views in `onCreate`.
2. Request location permission → on grant: fetch current location; else: fallback city.
3. Use `getCurrentLocation` with `Priority.PRIORITY_HIGH_ACCURACY`, then `loadWeatherByCoordinates`.
4. While loading, show `ProgressBar`; hide it after data arrives.
5. Update UI via `updateWeatherUI`, then load hourly forecast and set adapters.
6. Pull-to-refresh triggers `getCurrentLocation` again.

```kotlin
// MainActivity (key calls)
requestLocationPermission()
getCurrentLocation()
loadWeatherByCoordinates(lat, lon, "Current Location")
updateWeatherUI(weather)
loadHourlyForecast(lat, lon)
```

### H) Search and Debounced Geocoding
- Show/hide search container, focus the input, open keyboard.
- Debounce keystrokes by ~350ms; call `weatherRepository.geocodeCity(query)` on IO.
- Populate labels in `AutoCompleteTextView`; on select, hide search and call `loadWeatherByCoordinates` with chosen lat/lon.

### I) Weather Icon Mapping and Stats
- Map OpenWeather icon codes to local vector drawables with `WeatherIconMapper`.
- Compute simple percentages for wind/cloud/sun to visualize conditions.

```kotlin
val weatherIconRes = WeatherIconMapper.getWeatherIcon(weather.weather[0].icon)
weatherIcon.setImageResource(weatherIconRes)
cloudyPercentage.text = "${'$'}{WeatherIconMapper.getCloudPercentage(weather.clouds.all)}%"
```

### J) Error Handling and UX Patterns
- Wrap network calls in try/catch; propagate via `Result`.
- Show a Toast for user-facing errors; keep layout responsive.
- Provide a sensible fallback location when permissions are denied or GPS is unavailable.

### K) Theming, Spacing, and Typography
- Use a consistent spacing scale (e.g., 8dp multiples) and headline/body text sizes.
- Keep contrast high for readability (white text on dark purple background).
- Use card elevation and rounded corners to separate information.

### L) Optional Extensions
- Add Room cache for last known weather to show data instantly offline.
- Introduce ViewModel + LiveData/Flow to preserve state across rotations.
- Add settings (Celsius/Fahrenheit), favorites, and widgets.

---

## How to Export This Guide to PDF

Option A (Python):
```bash
python3 convert_to_pdf.py
```
This reads `WeatherApp_Development_Guide.md` by default. To export this file instead, run:
```bash
python3 - << 'PY'
from convert_to_pdf import markdown_to_pdf
markdown_to_pdf('Faculty_Presentation_Guide.md', 'Faculty_Presentation_Guide.pdf')
PY
```

Option B (Browser print):
- Open `WeatherApp_Development_Guide.html` and use Save as PDF with background graphics enabled.
