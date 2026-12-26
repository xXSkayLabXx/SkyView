package com.example.skyview.data.network

import java.io.IOException
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Interceptor
import okhttp3.Response

internal val weatherBaseUrl = "https://api.weatherapi.com/v1/".toHttpUrl()

internal class WeatherConfigurationException : IOException()

internal class WeatherKeyInterceptor(private val key: String) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val url = request.url
        if (key.isBlank() || url.scheme != weatherBaseUrl.scheme ||
            url.host != weatherBaseUrl.host || url.port != weatherBaseUrl.port ||
            !url.encodedPath.startsWith(weatherBaseUrl.encodedPath)
        ) {
            throw WeatherConfigurationException()
        }
        val authenticated = url.newBuilder().setQueryParameter("key", key).build()
        return chain.proceed(request.newBuilder().url(authenticated).build())
            .newBuilder().request(request).build()
    }
}
