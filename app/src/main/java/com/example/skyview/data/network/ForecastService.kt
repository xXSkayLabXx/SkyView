package com.example.skyview.data.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface ForecastService {
    @GET("forecast.json?days=3&lang=es")
    suspend fun forecast(@Query("q") query: String): Response<ForecastResponse>
}

@Serializable
data class ForecastResponse(
    val location: LocalTimeDto,
    val forecast: ForecastDto,
    val current: JsonElement? = null
)

@Serializable
internal data class CurrentWeatherDto(
    @SerialName("temp_c") val temperatureCelsius: Double,
    val condition: CurrentConditionDto
)

@Serializable
internal data class CurrentConditionDto(val text: String, val icon: JsonElement? = null)

@Serializable
data class LocalTimeDto(@SerialName("localtime") val localTime: String)

@Serializable
data class ForecastDto(@SerialName("forecastday") val days: List<ForecastDayDto>)

@Serializable
data class ForecastDayDto(val date: String, val day: DaySummaryDto)

@Serializable
data class DaySummaryDto(
    @SerialName("avgtemp_c") val averageCelsius: Double,
    val condition: ConditionDto
)

@Serializable
data class ConditionDto(val text: String, val icon: String? = null)
