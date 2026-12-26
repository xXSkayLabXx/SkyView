package com.example.skyview.data

import com.example.skyview.data.network.ForecastService
import com.example.skyview.data.network.safeRequest
import com.example.skyview.domain.DailyForecast
import com.example.skyview.domain.ForecastRepository
import com.example.skyview.domain.Location
import com.example.skyview.domain.Result
import javax.inject.Inject

class WeatherForecastRepository @Inject constructor(
    private val service: ForecastService
) : ForecastRepository {
    override suspend fun forecast(location: Location): Result<List<DailyForecast>> {
        val query = location.id?.let { "id:$it" } ?: "${location.name}, ${location.country}"
        return when (val response = safeRequest { service.forecast(query) }) {
            is Result.Failure -> response
            is Result.Success -> response.value.toForecast()
        }
    }
}
