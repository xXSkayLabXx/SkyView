package com.example.skyview.data.network

import com.example.skyview.di.NetworkModule
import com.example.skyview.di.weatherClient
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Retrofit

internal fun fixtureRetrofit(
    credential: String,
    status: Int,
    json: String,
    inspect: (Request) -> Unit
): Retrofit {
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
    return NetworkModule.retrofit(client, NetworkModule.json())
}
