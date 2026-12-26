package com.example.skyview.data.network

import com.example.skyview.di.NetworkModule
import com.example.skyview.di.weatherClient
import com.example.skyview.domain.NetworkError
import com.example.skyview.domain.Result
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Test
import retrofit2.http.GET
import retrofit2.http.Url

class WeatherNetworkTest {
    @Serializable
    data class City(val name: String)

    interface Fixture {
        @GET
        suspend fun fetch(@Url url: String): retrofit2.Response<City>
    }

    private val key = "test+credential"
    private val endpoint = "fixture.json?q=Lima&key=old&key=duplicate"

    private fun fixture(
        credential: String = key,
        status: Int = 200,
        json: String = """{"name":"Lima","extra":true}""",
        inspect: (Request) -> Unit = {}
    ): Fixture {
        val client = weatherClient(credential).newBuilder().addInterceptor { chain ->
            val request = chain.request()
            inspect(request)
            Response.Builder()
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .code(status)
                .message("Fixture")
                .header("Location", "https://example.org/")
                .body(json.toResponseBody("application/json".toMediaType()))
                .build()
        }.build()
        return NetworkModule.retrofit(client, NetworkModule.json()).create(Fixture::class.java)
    }

    @Test
    fun authenticatesOnceAndIgnoresUnknownFields() = runTest {
        var sent: Request? = null
        val service = fixture { sent = it }
        assertEquals(Result.Success(City("Lima")), safeRequest { service.fetch(endpoint) })
        val url = requireNotNull(sent).url
        assertEquals("https://api.weatherapi.com/v1/fixture.json", url.toString().substringBefore('?'))
        assertEquals("Lima", url.queryParameter("q"))
        assertEquals(listOf(key), url.queryParameterValues("key"))
    }

    @Test
    fun invalidConfigurationNeverReachesTransport() = runTest {
        var sent = false
        val blocked = Result.Failure(NetworkError.Configuration)
        assertEquals(blocked, safeRequest { fixture(" ") { sent = true }.fetch(endpoint) })
        for (target in listOf("https://example.org/", "/v2/", "http://api.weatherapi.com/v1/")) {
            assertEquals(blocked, safeRequest { fixture { sent = true }.fetch(target) })
        }
        assertFalse(sent)
    }

    @Test
    fun rejectsRedirectsAndSanitizesErrors() = runTest {
        assertFalse(weatherClient(key).followRedirects)
        for (status in listOf(302, 401, 429, 500)) {
            val result = safeRequest { fixture(status = status, json = key).fetch(endpoint) }
            assertEquals(Result.Failure(NetworkError.Http(status)), result)
            assertFalse(result.toString().contains(key))
        }
        assertEquals(Result.Failure(NetworkError.Decoding), safeRequest {
            fixture(json = "{}").fetch(endpoint)
        })
        assertEquals(Result.Failure(NetworkError.Decoding), safeRequest {
            fixture(status = 204).fetch(endpoint)
        })
    }

    @Test
    fun classifiesExceptionsWithoutExposingDetails() = runTest {
        for ((exception, error) in listOf(
            SocketTimeoutException(key) to NetworkError.Timeout,
            UnknownHostException(key) to NetworkError.Connectivity,
            IllegalStateException(key) to NetworkError.Unexpected
        )) {
            assertEquals(Result.Failure(error), safeRequest<City> { throw exception })
        }
    }

    @Test(expected = CancellationException::class)
    fun propagatesCancellation() = runTest {
        safeRequest<City> { throw CancellationException() }
    }
}
