package com.saksham.weatherapp.utils

import com.saksham.weatherapp.R

object WeatherIconMapper {
    
    fun getWeatherIcon(weatherCode: String): Int {
        return when (weatherCode) {
            "01d" -> R.drawable.clear_day
            "01n" -> R.drawable.clear_night
            "02d", "03d" -> R.drawable.cloudy_day
            "02n", "03n" -> R.drawable.cloudy_night
            "04d", "04n" -> R.drawable.cloudy_day
            "09d", "09n", "10d", "10n" -> R.drawable.rainy_day
            "11d", "11n" -> R.drawable.storm
            "13d", "13n" -> R.drawable.cloudy_day
            "50d", "50n" -> R.drawable.cloudy_day
            else -> R.drawable.clear_day
        }
    }
    
    fun getWindIcon(speed: Double): Int {
        return R.drawable.windy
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
