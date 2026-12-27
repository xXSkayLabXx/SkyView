package com.example.skyview.presentation.forecast

import androidx.lifecycle.viewModelScope
import app.cash.turbine.test
import com.example.skyview.domain.CurrentWeather
import com.example.skyview.domain.DailyForecast
import com.example.skyview.domain.ForecastRepository
import com.example.skyview.domain.GetForecastUseCase
import com.example.skyview.domain.Location
import com.example.skyview.domain.NetworkError
import com.example.skyview.domain.Result
import com.example.skyview.domain.WeatherForecast
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.time.LocalDate
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ForecastViewModelTest {
    private val repository = mockk<ForecastRepository>()
    private val city = Location("São Tomé & Príncipe", "São Tomé", 123)
    private val days = List(3) { DailyForecast(LocalDate.of(2026, 2, it + 1), 18.4, "Sol", null) }
    private val forecast = WeatherForecast(CurrentWeather(15.2, "Lluvia", null), days)

    @Before
    fun setup() = Dispatchers.setMain(StandardTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun model(location: Location = city) =
        ForecastViewModel(location, GetForecastUseCase(repository))

    @Test
    fun retainsLocationAndLoadsOnceAcrossCollectors() = runTest {
        val selected = city.copy(id = null)
        val response = CompletableDeferred<Result<WeatherForecast>>()
        coEvery { repository.forecast(selected) } coAnswers { response.await() }
        val model = model(selected)
        model.uiState.test { assertEquals(ForecastUiState(selected), awaitItem()) }
        runCurrent()
        model.uiState.test {
            assertEquals(ForecastUiState(selected), awaitItem())
            response.complete(Result.Success(forecast))
            assertEquals(ForecastUiState(selected, ForecastStatus.Success(forecast)), awaitItem())
        }
        model.retry()
        runCurrent()
        coVerify(exactly = 1) { repository.forecast(selected) }
    }

    @Test
    fun retriesTheSameCityOnceWhilePending() = runTest {
        val retry = CompletableDeferred<Result<WeatherForecast>>()
        coEvery { repository.forecast(city) } returns Result.Failure(NetworkError.Timeout) coAndThen {
            retry.await()
        }
        val model = model()
        model.uiState.test {
            assertEquals(ForecastUiState(city), awaitItem())
            assertEquals(ForecastUiState(city, ForecastStatus.Error(NetworkError.Timeout)), awaitItem())
            model.retry()
            model.retry()
            assertEquals(ForecastUiState(city), awaitItem())
            retry.complete(Result.Success(forecast))
            assertEquals(ForecastUiState(city, ForecastStatus.Success(forecast)), awaitItem())
        }
        coVerify(exactly = 2) { repository.forecast(city) }
    }

    @Test
    fun cancellingDestinationWorkNeverShowsAnError() = runTest {
        val cancelled = CompletableDeferred<Unit>()
        coEvery { repository.forecast(city) } coAnswers {
            try {
                awaitCancellation()
            } finally {
                cancelled.complete(Unit)
            }
        }
        val model = model()
        runCurrent()
        model.viewModelScope.cancel()
        runCurrent()
        assertTrue(cancelled.isCompleted)
        assertEquals(ForecastUiState(city), model.uiState.value)
    }
}
