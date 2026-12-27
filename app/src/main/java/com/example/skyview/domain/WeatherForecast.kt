package com.example.skyview.domain

data class WeatherForecast(
    val current: CurrentWeather?,
    val days: List<DailyForecast>
)

data class CurrentWeather(
    val temperatureCelsius: Double,
    val condition: String,
    val iconUrl: String?
)
