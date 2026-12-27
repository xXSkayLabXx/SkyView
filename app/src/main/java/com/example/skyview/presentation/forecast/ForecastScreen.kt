package com.example.skyview.presentation.forecast

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.skyview.R
import com.example.skyview.domain.CurrentWeather
import com.example.skyview.domain.DailyForecast
import com.example.skyview.domain.Location
import com.example.skyview.domain.WeatherForecast
import com.example.skyview.presentation.components.NetworkErrorCard
import com.example.skyview.presentation.theme.ForecastAmber
import com.example.skyview.presentation.theme.ForecastBlue
import com.example.skyview.presentation.theme.ForecastIndigo
import com.example.skyview.presentation.theme.SkyViewTheme
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val spanish = Locale.forLanguageTag("es")

@Composable
fun ForecastScreen(state: ForecastUiState, onBack: () -> Unit, onRetry: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(colors.primaryContainer, colors.background)))
            .windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.displayCutout)),
        contentAlignment = Alignment.TopCenter
    ) {
        val landscape = maxWidth > maxHeight
        val pane = Modifier.widthIn(max = if (landscape) 1040.dp else 600.dp)
            .fillMaxSize().padding(horizontal = 20.dp)
        if (landscape) {
            Row(pane, horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                Column(Modifier.weight(0.85f)) {
                    BackButton(onBack)
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        LocationHeader(state)
                    }
                }
                Column(Modifier.weight(1.15f).verticalScroll(rememberScrollState()).padding(top = 16.dp)) {
                    ForecastContent(state.status, onRetry)
                }
            }
        } else {
            Column(pane) {
                BackButton(onBack)
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    LocationHeader(state)
                    ForecastContent(state.status, onRetry)
                }
            }
        }
    }
}

@Composable
private fun BackButton(onBack: () -> Unit) {
    IconButton(
        onClick = onBack,
        modifier = Modifier.padding(vertical = 8.dp).size(48.dp)
            .background(MaterialTheme.colorScheme.surface, CircleShape)
    ) {
        Icon(
            painterResource(R.drawable.ic_back),
            stringResource(R.string.forecast_back),
            tint = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun LocationHeader(state: ForecastUiState) {
    val location = state.location
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 20.dp)) {
        Text(
            location.name,
            modifier = Modifier.semantics { heading() },
            color = colors.onPrimaryContainer,
            style = MaterialTheme.typography.headlineLarge
        )
        Row(
            Modifier.padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(painterResource(R.drawable.ic_pin), null, Modifier.size(18.dp), tint = colors.primary)
            Text(location.country, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge)
        }
        val status = state.status
        if (status is ForecastStatus.Success) {
            Spacer(Modifier.height(20.dp))
            CurrentConditions(status.forecast.current)
        }
    }
}

@Composable
private fun CurrentConditions(current: CurrentWeather?) {
    if (current == null) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.secondaryContainer
        ) {
            Text(
                stringResource(R.string.weather_now_unavailable),
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyLarge
            )
        }
    } else {
        WeatherCard(
            title = stringResource(R.string.weather_now),
            celsius = current.temperatureCelsius,
            condition = current.condition,
            iconUrl = current.iconUrl,
            isCurrent = true
        )
    }
}

@Composable
private fun ForecastContent(status: ForecastStatus, onRetry: () -> Unit) {
    AnimatedContent(
        targetState = status,
        modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
        transitionSpec = {
            fadeIn(animationSpec = tween(durationMillis = 150)) togetherWith
                    fadeOut(animationSpec = tween(durationMillis = 100))
        },
        contentKey = { it::class },
        contentAlignment = Alignment.TopCenter,
        label = "Forecast content"
    ) { current ->
        when (current) {
            ForecastStatus.Loading -> Column(
                modifier = Modifier.padding(vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator()
                Text(stringResource(R.string.forecast_loading), color = MaterialTheme.colorScheme.onBackground)
            }
            is ForecastStatus.Error -> NetworkErrorCard(
                error = current.reason,
                onRetry = onRetry,
                title = R.string.forecast_error
            )
            is ForecastStatus.Success -> Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    stringResource(R.string.forecast_title),
                    modifier = Modifier.semantics { heading() },
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleMedium
                )
                current.forecast.days.forEachIndexed { index, day ->
                    DayCard(day, today = index == 0)
                }
            }
        }
    }
}

@Composable
private fun DayCard(day: DailyForecast, today: Boolean) {
    val date = if (today) {
        val format = DateTimeFormatter.ofPattern(stringResource(R.string.forecast_date_pattern), spanish)
        stringResource(R.string.forecast_today, day.date.format(format))
    } else {
        val format = DateTimeFormatter.ofPattern(stringResource(R.string.forecast_weekday_pattern), spanish)
        day.date.format(format).replaceFirstChar { it.titlecase(spanish) }
    }
    WeatherCard(date, day.averageCelsius, day.condition, day.iconUrl, isCurrent = false)
}

@Composable
private fun WeatherCard(
    title: String,
    celsius: Double,
    condition: String,
    iconUrl: String?,
    isCurrent: Boolean
) {
    val colors = MaterialTheme.colorScheme
    val temperature = stringResource(
        R.string.forecast_celsius,
        NumberFormat.getNumberInstance(spanish).format(celsius)
    )
    val background = if (isCurrent) {
        Modifier.background(Brush.linearGradient(listOf(ForecastIndigo, ForecastBlue)))
    } else Modifier

    Surface(
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        shape = RoundedCornerShape(if (isCurrent) 24.dp else 20.dp),
        border = if (isCurrent) null else BorderStroke(1.dp, colors.outlineVariant),
        contentColor = if (isCurrent) Color.White else colors.onSurface
    ) {
        Column(background.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                ConditionIcon(iconUrl, Modifier.size(if (isCurrent) 80.dp else 56.dp))
                Column {
                    Text(
                        temperature,
                        color = if (isCurrent) ForecastAmber else colors.tertiary,
                        style = if (isCurrent) MaterialTheme.typography.displayMedium else MaterialTheme.typography.headlineSmall
                    )
                    if (!isCurrent) {
                        Text(stringResource(R.string.forecast_average), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            Text(condition, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Preview
@Preview(widthDp = 740, heightDp = 360, fontScale = 1.5f)
@Composable
private fun ForecastPreview() {
    ForecastPreviewContent(CurrentWeather(14.2, "Lluvia ligera intermitente", null))
}

@Preview
@Composable
private fun UnavailableObservationPreview() {
    ForecastPreviewContent(null)
}

@Composable
private fun ForecastPreviewContent(current: CurrentWeather?) {
    val days = List(3) { offset ->
        DailyForecast(LocalDate.of(2026, 1, 31).plusDays(offset.toLong()), 17.5 + offset, "Nublado", null)
    }
    SkyViewTheme {
        val forecast = WeatherForecast(current, days)
        ForecastScreen(ForecastUiState(Location("Bogotá", "Colombia"), ForecastStatus.Success(forecast)), {}, {})
    }
}
