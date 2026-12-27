package com.example.skyview.domain

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.time.LocalDate
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GetForecastUseCaseTest {
    @Test
    fun forwardsSelectedLocationAndPreservesOutcomes() = runTest {
        val repository = mockk<ForecastRepository>()
        val forecast = GetForecastUseCase(repository)
        val location = Location("Lima", "Perú", 42)
        val days = List(3) { DailyForecast(LocalDate.of(2026, 2, it + 1), 20.5, "Sol", null) }
        val report = WeatherForecast(CurrentWeather(24.0, "Nublado", null), days)
        val outcomes = listOf(Result.Success(report), Result.Failure(NetworkError.Timeout))
        coEvery { repository.forecast(location) } returnsMany outcomes

        outcomes.forEach { assertEquals(it, forecast(location)) }
        coVerify(exactly = 2) { repository.forecast(location) }
    }
}
