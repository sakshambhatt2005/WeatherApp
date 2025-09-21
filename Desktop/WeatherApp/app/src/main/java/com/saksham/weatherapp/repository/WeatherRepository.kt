package com.saksham.weatherapp.repository

import com.saksham.weatherapp.api.ApiClient
import com.saksham.weatherapp.models.ForecastResponse
import com.saksham.weatherapp.models.WeatherResponse
import com.saksham.weatherapp.models.GeocodeResult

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
    
    suspend fun getForecastByCity(cityName: String): Result<ForecastResponse> {
        return try {
            val response = apiService.getForecastByCity(cityName, apiKey)
            if (response.isSuccessful) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch forecast data: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun geocodeCity(query: String): Result<List<GeocodeResult>> {
        return try {
            val response = apiService.geocodeCity(query = query, limit = 5, apiKey = apiKey)
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Failed geocoding: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
