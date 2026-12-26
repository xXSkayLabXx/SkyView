package com.example.skyview.data

import com.example.skyview.data.network.LocationService
import com.example.skyview.data.network.fixtureRetrofit
import com.example.skyview.di.LocationModule
import com.example.skyview.domain.Location
import com.example.skyview.domain.NetworkError
import com.example.skyview.domain.Result
import io.mockk.coEvery
import io.mockk.mockk
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import okhttp3.Request
import org.junit.Assert.assertEquals
import org.junit.Test

class WeatherLocationRepositoryTest {
    private fun repository(
        json: String = "[]",
        status: Int = 200,
        key: String = "fixture",
        inspect: (Request) -> Unit = {}
    ): WeatherLocationRepository {
        val retrofit = fixtureRetrofit(key, status, json, inspect)
        return WeatherLocationRepository(LocationModule.service(retrofit))
    }

    @Test
    fun searchesWithEncodedQueryAndPreservesAllMatchesInOrder() = runTest {
        var sent: Request? = null
        val repository = repository(
            """[
                {"name":"São Paulo","country":"Brazil","id":1},
                {"name":"São Paulo","country":"Portugal","id":2},
                {"name":"São Paulo","country":"Angola"}
            ]"""
        ) { sent = it }
        val locations = listOf(
            Location("São Paulo", "Brazil", 1),
            Location("São Paulo", "Portugal", 2),
            Location("São Paulo", "Angola")
        )
        assertEquals(Result.Success(locations), repository.search("São Paulo"))
        val request = requireNotNull(sent)
        assertEquals("GET", request.method)
        assertEquals("/v1/search.json", request.url.encodedPath)
        assertEquals(listOf("São Paulo"), request.url.queryParameterValues("q"))
        assertEquals(listOf("fixture"), request.url.queryParameterValues("key"))
    }

    @Test
    fun distinguishesEmptyFromFailure() = runTest {
        assertEquals(Result.Success(emptyList<Location>()), repository().search("xx"))
        assertEquals(Result.Failure(NetworkError.Decoding), repository("[{}]").search("xx"))
        assertEquals(Result.Failure(NetworkError.Http(429)), repository(status = 429).search("xx"))
        assertEquals(Result.Failure(NetworkError.Configuration), repository(key = "").search("xx"))
        assertEquals(Result.Failure(NetworkError.Timeout), repository { throw SocketTimeoutException() }.search("xx"))
        assertEquals(Result.Failure(NetworkError.Connectivity), repository { throw UnknownHostException() }.search("xx"))
    }

    @Test(expected = CancellationException::class)
    fun propagatesCancellation() = runTest {
        val service = mockk<LocationService>()
        coEvery { service.search("Li") } throws CancellationException()
        WeatherLocationRepository(service).search("Li")
    }
}
