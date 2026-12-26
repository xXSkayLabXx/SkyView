package com.example.skyview.domain

import javax.inject.Inject

class GetForecastUseCase @Inject constructor(private val repository: ForecastRepository) {
    suspend operator fun invoke(location: Location): Result<List<DailyForecast>> =
        repository.forecast(location)
}
