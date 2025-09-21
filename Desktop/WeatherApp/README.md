# Weather App - Fully Functional

A beautiful Android weather application built with Kotlin and XML that provides real-time weather data using OpenWeatherMap API.

## 🌟 Features

### Current Weather Screen
- **Real-time weather data** from OpenWeatherMap API
- **Location services** with automatic location detection
- **City search** functionality with search icon
- **Current weather conditions** with temperature, description, and date
- **Weather statistics** showing cloudiness, wind speed, and sun percentage
- **Hourly forecast** with next 5 hours of weather data
- **Dynamic weather icons** based on actual weather conditions

### 7-Day Forecast Screen
- **Detailed 7-day forecast** with real weather data
- **Highlighted today's weather** with comprehensive details
- **Daily forecast list** with weather conditions and precipitation probability
- **Navigation** between current weather and forecast screens

### Technical Features
- **Location permissions** handling
- **Network error handling** with user-friendly messages
- **Loading indicators** for better UX
- **Search functionality** with real-time city search
- **Responsive UI** that adapts to different screen sizes

## 🛠️ Setup Instructions

### Prerequisites
- Android Studio Arctic Fox or later
- Android SDK 28 or higher
- Internet connection for API calls

### Installation

1. **Clone or download** the project to your local machine

2. **Open Android Studio** and select "Open an existing project"

3. **Navigate to the project folder** and select it

4. **Wait for Gradle sync** to complete (this may take a few minutes)

5. **Add your API key** (already included: `5b47f90f469af0811e295509554cbaca`)

6. **Build and run** the project on an Android device or emulator

### Permissions
The app will automatically request the following permissions:
- **Location access** - to get your current location for weather data
- **Internet access** - to fetch weather data from OpenWeatherMap API

## 📱 How to Use

### Getting Started
1. **Launch the app** - it will automatically request location permission
2. **Allow location access** for automatic weather detection
3. **View current weather** for your location

### Searching for Cities
1. **Tap the search icon** (🔍) in the top-right corner
2. **Type a city name** (minimum 3 characters)
3. **Select from results** or wait for automatic search
4. **View weather** for the selected city

### Viewing Forecast
1. **Tap "Next week"** at the bottom of the main screen
2. **View 7-day forecast** with detailed weather information
3. **Use back button** to return to current weather

## 🎨 UI Design

### Color Scheme
- **Dark Purple Background** (#2D1B69) - Main app background
- **Card Background** (#3A2A7A) - Weather cards and containers
- **Light Purple** (#4A3C8A) - Selected states and accents
- **Light Blue** (#87CEEB) - Highlighted forecast card
- **White Text** - Primary text color
- **Yellow Accents** - Weather icons and highlights

### Weather Icons
- **Dynamic icons** that change based on weather conditions
- **Sunny, Cloudy, Rainy, Windy** conditions supported
- **Wind level indicators** with different intensities
- **Custom vector drawables** for crisp display

## 🔧 Technical Architecture

### Dependencies
- **Retrofit 2.9.0** - HTTP client for API calls
- **Gson** - JSON parsing
- **Google Play Services Location** - Location services
- **CardView** - Material Design cards
- **Coroutines** - Asynchronous programming

### API Integration
- **OpenWeatherMap API** for weather data
- **Current weather endpoint** for real-time data
- **5-day forecast endpoint** for hourly and daily forecasts
- **Error handling** for network issues and API failures

### File Structure
```
app/src/main/
├── java/com/saksham/weatherapp/
│   ├── MainActivity.kt              # Main weather screen
│   ├── ForecastActivity.kt          # 7-day forecast screen
│   ├── WeatherApplication.kt        # Application class
│   ├── api/
│   │   ├── WeatherApiService.kt     # API interface
│   │   └── ApiClient.kt             # Retrofit client
│   ├── models/
│   │   ├── WeatherResponse.kt       # Current weather data model
│   │   └── ForecastResponse.kt      # Forecast data model
│   ├── repository/
│   │   └── WeatherRepository.kt     # Data repository
│   └── utils/
│       └── WeatherIconMapper.kt     # Weather icon mapping
├── res/
│   ├── layout/
│   │   ├── activity_main.xml        # Main screen layout
│   │   ├── activity_forecast.xml    # Forecast screen layout
│   │   ├── hourly_forecast_item.xml # Hourly forecast item
│   │   └── daily_forecast_item.xml  # Daily forecast item
│   ├── drawable/
│   │   ├── ic_*.xml                 # Weather icons
│   │   └── *_background.xml         # Background shapes
│   └── values/
│       └── colors.xml               # Color definitions
└── AndroidManifest.xml             # App configuration
```

## 🌐 API Configuration

### OpenWeatherMap API
- **Base URL**: `https://api.openweathermap.org/data/2.5/`
- **API Key**: `5b47f90f469af0811e295509554cbaca` (included)
- **Units**: Metric (Celsius)
- **Language**: English

### Endpoints Used
- `GET /weather` - Current weather data
- `GET /forecast` - 5-day weather forecast

## 🚀 Features Implemented

✅ **Real-time weather data** from OpenWeatherMap API  
✅ **Location services** with permission handling  
✅ **City search** functionality  
✅ **Current weather display** with temperature, conditions, and stats  
✅ **Hourly forecast** (next 5 hours)  
✅ **7-day forecast** with detailed information  
✅ **Dynamic weather icons** based on conditions  
✅ **Wind level indicators** with different intensities  
✅ **Error handling** for network and API issues  
✅ **Loading indicators** for better user experience  
✅ **Responsive UI** that matches the original design  
✅ **Navigation** between screens  
✅ **Search functionality** with real-time results  

## 🔧 Troubleshooting

### Common Issues

1. **Location not working**
   - Ensure location permissions are granted
   - Check if location services are enabled on device
   - App will fallback to London if location unavailable

2. **Weather data not loading**
   - Check internet connection
   - Verify API key is valid
   - Check device's network settings

3. **Search not working**
   - Ensure internet connection
   - Try typing city name in English
   - Check if city exists in OpenWeatherMap database

4. **App crashes on startup**
   - Check Android version (minimum API 28)
   - Ensure all dependencies are properly synced
   - Try cleaning and rebuilding the project

## 📄 License

This project is created for educational purposes. The OpenWeatherMap API key provided is for demonstration purposes only.

## 🤝 Contributing

Feel free to fork this project and submit pull requests for improvements!

---

**Enjoy your beautiful weather app! 🌤️**
