package com.example.skyview.data

import com.example.skyview.data.network.ForecastResponse
import com.example.skyview.domain.DailyForecast
import com.example.skyview.domain.NetworkError
import com.example.skyview.domain.Result
import java.time.LocalDate
import java.time.DateTimeException
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

internal fun ForecastResponse.toForecast(): Result<List<DailyForecast>> {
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
        Result.Success(days)
    } catch (_: DateTimeException) {
        invalid
    }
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
