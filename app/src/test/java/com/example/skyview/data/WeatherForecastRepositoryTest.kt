package com.example.skyview.data

import com.example.skyview.data.network.ForecastService
import com.example.skyview.data.network.fixtureRetrofit
import com.example.skyview.di.ForecastModule
import com.example.skyview.domain.DailyForecast
import com.example.skyview.domain.Location
import com.example.skyview.domain.NetworkError
import com.example.skyview.domain.Result
import io.mockk.coEvery
import io.mockk.mockk
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.time.LocalDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import okhttp3.Request
import org.junit.Assert.*
import org.junit.Test

class WeatherForecastRepositoryTest {
    private val city = Location("São Paulo", "Brasil", 42)
    private val icon = "https://cdn.weatherapi.com/weather/64x64/day/113.png"
    private val payload = """
        {
          "location":{"localtime":"2026-01-31 23:58"},
          "forecast":{"forecastday":[
            {"date":"2026-02-02","day":{"avgtemp_c":5,"condition":{"text":"Lluvia"}}},
            {"date":"2026-01-31","day":{"avgtemp_c":-2.5,"condition":{"text":"Sol","icon":"//cdn.weatherapi.com/weather/64x64/day/113.png"}}},
            {"date":"2026-02-01","day":{"avgtemp_c":0.3,"condition":{"text":"Nieve","icon":"$icon"}}}
          ]}
        }
    """.trimIndent()

    private fun repository(
        json: String = payload,
        status: Int = 200,
        key: String = "fixture",
        inspect: (Request) -> Unit = {}
    ): WeatherForecastRepository {
        val retrofit = fixtureRetrofit(key, status, json, inspect)
        return WeatherForecastRepository(ForecastModule.service(retrofit))
    }

    @Test
    fun requestsThreeSpanishDaysByIdOrEncodedLocation() = runTest {
        for ((selection, query) in listOf(city to "id:42", city.copy(id = null) to "São Paulo, Brasil")) {
            var request: Request? = null
            repository { request = it }.forecast(selection)
            val sent = requireNotNull(request)
            assertEquals("GET", sent.method)
            assertEquals("/v1/forecast.json", sent.url.encodedPath)
            assertEquals(listOf("3"), sent.url.queryParameterValues("days"))
            assertEquals(listOf("es"), sent.url.queryParameterValues("lang"))
            assertEquals(listOf(query), sent.url.queryParameterValues("q"))
            assertEquals(listOf("fixture"), sent.url.queryParameterValues("key"))
        }
    }

    @Test
    fun ordersThreeDaysUsingLocalDateAndPreservesAverages() = runTest {
        val expected = listOf(
            DailyForecast(LocalDate.of(2026, 1, 31), -2.5, "Sol", icon),
            DailyForecast(LocalDate.of(2026, 2, 1), 0.3, "Nieve", icon),
            DailyForecast(LocalDate.of(2026, 2, 2), 5.0, "Lluvia", null)
        )
        assertEquals(Result.Success(expected), repository().forecast(city))
    }

    @Test
    fun rejectsMissingDuplicateOrInvalidDaysAndMalformedValues() = runTest {
        val invalid = listOf(
            "{}",
            payload.replace("2026-02-02", "2026-02-03"),
            payload.replace("2026-02-02", "2026-02-01"),
            payload.replace("2026-02-02", "2026-02-30"),
            payload.replace("2026-01-31 23:58", "invalid"),
            payload.replace("2026-01-31 23:58", "2026-02-01 0:01"),
            payload.replace("Lluvia", " "),
            payload.replace("avgtemp_c", "maxtemp_c"),
            payload.replace("-2.5", "null")
        )
        invalid.forEach {
            assertEquals(Result.Failure(NetworkError.Decoding), repository(it).forecast(city))
        }
    }

    @Test
    fun iconUrlsRequireValidHttps() {
        assertEquals(icon, normalizeIconUrl(icon))
        assertEquals(icon, normalizeIconUrl(icon.removePrefix("https:")))
        assertNull(normalizeIconUrl("$icon?key=fixture"))
        for (bad in listOf(null, "", "http://example.org/icon", "https://", "//bad host/x", "file:///tmp")) {
            assertNull(normalizeIconUrl(bad))
        }
    }

    @Test
    fun mapsTransportErrors() = runTest {
        assertEquals(Result.Failure(NetworkError.Http(403)), repository(status = 403).forecast(city))
        assertEquals(Result.Failure(NetworkError.Configuration), repository(key = "").forecast(city))
        val offline = repository { throw UnknownHostException() }
        val timeout = repository { throw SocketTimeoutException() }
        assertEquals(Result.Failure(NetworkError.Connectivity), offline.forecast(city))
        assertEquals(Result.Failure(NetworkError.Timeout), timeout.forecast(city))
    }

    @Test(expected = CancellationException::class)
    fun propagatesCancellation() = runTest {
        val service = mockk<ForecastService>()
        coEvery { service.forecast(any()) } throws CancellationException()
        WeatherForecastRepository(service).forecast(city)
    }
}
