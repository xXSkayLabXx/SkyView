package com.example.skyview.data.network

import com.example.skyview.domain.NetworkError
import com.example.skyview.domain.Result
import java.io.IOException
import java.io.InterruptedIOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import retrofit2.Response

suspend fun <T : Any> safeRequest(call: suspend () -> Response<T>): Result<T> {
    return try {
        currentCoroutineContext().ensureActive()
        val response = call()
        currentCoroutineContext().ensureActive()
        val body = response.body()
        when {
            !response.isSuccessful -> {
                response.errorBody()?.close()
                Result.Failure(NetworkError.Http(response.code()))
            }
            body == null -> Result.Failure(NetworkError.Decoding)
            else -> Result.Success(body)
        }
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (exception: Exception) {
        currentCoroutineContext().ensureActive()
        val error = when (exception) {
            is WeatherConfigurationException -> NetworkError.Configuration
            is HttpException -> NetworkError.Http(exception.code())
            is SerializationException -> NetworkError.Decoding
            is InterruptedIOException -> NetworkError.Timeout
            is IOException -> NetworkError.Connectivity
            else -> NetworkError.Unexpected
        }
        Result.Failure(error)
    }
}
