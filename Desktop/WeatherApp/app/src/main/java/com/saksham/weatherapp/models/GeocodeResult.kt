package com.saksham.weatherapp.models

data class GeocodeResult(
    val name: String,
    val lat: Double,
    val lon: Double,
    val country: String,
    val state: String?
)
