package com.example.skyview.data

import com.example.skyview.data.network.CurrentWeatherDto
import com.example.skyview.data.network.ForecastResponse
import com.example.skyview.domain.CurrentWeather
import com.example.skyview.domain.DailyForecast
import com.example.skyview.domain.NetworkError
import com.example.skyview.domain.Result
import com.example.skyview.domain.WeatherForecast
import java.time.DateTimeException
import java.time.LocalDate
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.decodeFromJsonElement
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

internal fun ForecastResponse.toForecast(): Result<WeatherForecast> {
    val invalid = Result.Failure(NetworkError.Decoding)
    return try {
        val today = LocalDate.parse(location.localTime.substringBefore(' '))
        val byDate = forecast.days.associateBy { LocalDate.parse(it.date) }
        if (byDate.size != forecast.days.size) return invalid

        val days = List(3) { offset ->
            val date = today.plusDays(offset.toLong())
            val day = byDate[date]?.day ?: return invalid
            if (!day.averageCelsius.isFinite() || day.condition.text.isBlank()) return invalid
            DailyForecast(
                date = date,
                averageCelsius = day.averageCelsius,
                condition = day.condition.text.trim(),
                iconUrl = normalizeIconUrl(day.condition.icon)
            )
        }
        Result.Success(WeatherForecast(current?.toCurrentWeather(), days))
    } catch (_: DateTimeException) {
        invalid
    }
}

private val observationJson = Json { ignoreUnknownKeys = true }

// A malformed observation must not discard three valid forecast days.
private fun JsonElement.toCurrentWeather(): CurrentWeather? {
    val observation = try {
        observationJson.decodeFromJsonElement<CurrentWeatherDto>(this)
    } catch (_: SerializationException) {
        return null
    }
    val temperature = observation.temperatureCelsius
    val description = observation.condition.text.trim()
    if (!temperature.isFinite() || description.isEmpty()) return null
    val icon = observation.condition.icon as? JsonPrimitive
    return CurrentWeather(temperature, description, normalizeIconUrl(icon?.content))
}

internal fun normalizeIconUrl(raw: String?): String? {
    val value = raw?.trim() ?: return null
    val url = when {
        value.startsWith("//") -> "https:$value"
        value.startsWith("https://", ignoreCase = true) -> value
        else -> return null
    }
    val parsed = url.toHttpUrlOrNull() ?: return null
    if (parsed.queryParameterNames.any { it.equals("key", ignoreCase = true) }) return null
    return parsed.toString()
}
