package com.example.skyview.domain

fun interface ForecastRepository {
    suspend fun forecast(location: Location): Result<List<DailyForecast>>
}
