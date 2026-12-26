package com.example.skyview.domain

import java.time.LocalDate

data class DailyForecast(
    val date: LocalDate,
    val averageCelsius: Double,
    val condition: String,
    val iconUrl: String?
)
