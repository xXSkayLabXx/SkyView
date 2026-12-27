package com.example.skyview

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.test.platform.app.InstrumentationRegistry
import com.example.skyview.di.ForecastModule
import com.example.skyview.di.LocationModule
import com.example.skyview.domain.CurrentWeather
import com.example.skyview.domain.DailyForecast
import com.example.skyview.domain.ForecastRepository
import com.example.skyview.domain.Location
import com.example.skyview.domain.LocationRepository
import com.example.skyview.domain.NetworkError
import com.example.skyview.domain.Result
import com.example.skyview.domain.WeatherForecast
import com.example.skyview.presentation.components.NetworkErrorCard
import com.example.skyview.presentation.forecast.ForecastScreen
import com.example.skyview.presentation.forecast.ForecastStatus
import com.example.skyview.presentation.forecast.ForecastUiState
import com.example.skyview.presentation.search.SearchScreen
import com.example.skyview.presentation.search.SearchUiState
import com.example.skyview.presentation.theme.SkyViewTheme
import dagger.hilt.android.testing.BindValue
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.UninstallModules
import java.time.LocalDate
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.coroutines.channels.Channel
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

private val forecastDays = listOf(
    DailyForecast(LocalDate.of(2026, 1, 31), 4.0, "Sol", null),
    DailyForecast(LocalDate.of(2026, 2, 1), -2.5, "Parcialmente nublado", null),
    DailyForecast(LocalDate.of(2026, 2, 2), 6.3, "Lluvia ligera intermitente", null)
)

@HiltAndroidTest
@UninstallModules(LocationModule::class, ForecastModule::class)
class SkyViewTest {
    private val calls = CopyOnWriteArrayList<String>()
    private val responses = Channel<Result<List<Location>>>(Channel.UNLIMITED)
    private val selections = CopyOnWriteArrayList<Location>()
    private val forecasts = Channel<Result<WeatherForecast>>(Channel.UNLIMITED)

    @BindValue
    @JvmField
    val forecastRepository = ForecastRepository { location ->
        selections.add(location)
        forecasts.receive()
    }

    @BindValue
    @JvmField
    val repository: LocationRepository = object : LocationRepository {
        override suspend fun search(query: String): Result<List<Location>> {
            calls.add(query)
            return responses.receive()
        }
    }

    @get:Rule(order = 0) val hilt = HiltAndroidRule(this)
    @get:Rule(order = 1) val compose = createAndroidComposeRule<MainActivity>()

    private val field get() = compose.onNode(hasSetTextAction())
    private val back get() = compose.onNodeWithContentDescription(compose.activity.getString(R.string.forecast_back))

    private fun awaitText(text: String) {
        compose.waitUntil(10_000) {
            compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText(text).performScrollTo().assertIsDisplayed()
    }

    private fun rotate() {
        val landscape = compose.activity.resources.configuration.orientation ==
            Configuration.ORIENTATION_LANDSCAPE
        compose.activityRule.scenario.onActivity {
            it.requestedOrientation = if (landscape) ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            else ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        }
        compose.waitUntil(10_000) {
            val orientation = compose.activity.resources.configuration.orientation
            (orientation == Configuration.ORIENTATION_LANDSCAPE) != landscape
        }
        compose.waitForIdle()
    }

    @Test
    fun mainSurvivesRotationAndBackDoesNotRevealSplash() {
        val title = compose.activity.getString(R.string.empty_title)
        awaitText(title)
        rotate()
        awaitText(title)
        assertEquals(0, calls.size)
        compose.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        compose.waitUntil(5_000) {
            !compose.activityRule.scenario.state.isAtLeast(Lifecycle.State.STARTED)
        }
    }

    @Test
    fun longResultAndClearControlRemainReachableWhileEditing() {
        val location = Location("San Fernando del Valle de Catamarca", "Argentina")
        awaitText(compose.activity.getString(R.string.empty_title))
        field.performScrollTo().performClick()
        field.performTextInput("San")
        responses.trySend(Result.Success(listOf(location)))
        repeat(2) { index ->
            if (index == 1) rotate()
            field.performScrollTo().performClick()
            field.assertTextContains("San")
            val clear = compose.onNodeWithContentDescription(compose.activity.getString(R.string.clear_search))
            clear.performScrollTo().assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp)
            awaitText(location.name)
            awaitText(location.country)
        }
        assertEquals(listOf("San"), calls)
    }

    @Test
    fun secondMatchSurvivesRotationAndRetryThenReturnsToSearch() {
        val first = Location("São José", "Brasil", 1)
        val second = Location("São José", "Portugal", 2)
        awaitText(compose.activity.getString(R.string.empty_title))
        field.performTextReplacement(" São ")
        responses.trySend(Result.Success(listOf(first, second)))
        awaitText(second.country)
        compose.onNodeWithText(second.country).assertHasClickAction().performTouchInput { doubleClick() }
        val loading = compose.activity.getString(R.string.forecast_loading)
        awaitText(loading)
        awaitText(second.name)
        awaitText(second.country)
        back.assertHeightIsAtLeast(48.dp).assertWidthIsAtLeast(48.dp)
        rotate()
        awaitText(loading)
        assertEquals(listOf(second), selections)

        forecasts.trySend(Result.Failure(NetworkError.Timeout))
        val error = compose.activity.getString(R.string.forecast_error)
        awaitText(error)
        awaitText(compose.activity.getString(R.string.error_timeout))
        rotate()
        awaitText(error)
        awaitText(second.name)
        assertEquals(listOf(second), selections)
        compose.onNodeWithText(compose.activity.getString(R.string.retry))
            .performScrollTo().assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp).performClick()
        awaitText(loading)
        val current = CurrentWeather(-1.5, "Nieve", null)
        forecasts.trySend(Result.Success(WeatherForecast(current, forecastDays)))
        repeat(2) { index ->
            if (index == 1) rotate()
            awaitText(second.name)
            awaitText(second.country)
            awaitText("Nieve")
            compose.onNodeWithText("Nieve").assertTextContains("Ahora").assertTextContains("-1,5 °C")
            awaitText(compose.activity.getString(R.string.forecast_title))
            awaitText("Sol")
            compose.onNodeWithText("Sol").assertTextContains("Hoy · 31 enero").assertTextContains("4 °C")
                .assertTextContains("Media diaria")
            compose.onAllNodesWithText("Media diaria").assertCountEquals(3)
            awaitText("Parcialmente nublado")
            compose.onNodeWithText("Parcialmente nublado").assertTextContains("Domingo 1").assertTextContains("-2,5 °C")
            awaitText("Lluvia ligera intermitente")
            compose.onNodeWithText("Lluvia ligera intermitente").assertTextContains("Lunes 2").assertTextContains("6,3 °C")
        }
        assertEquals(listOf(second, second), selections)
        back.performClick()
        awaitText(first.country)
        awaitText(second.country)
        field.assertTextContains(" São ")
        assertEquals(listOf("São"), calls)
    }

    @Test
    fun missingObservationKeepsTheThreeDaysAcrossRotation() {
        val city = Location("Cali", "Colombia", 3)
        awaitText(compose.activity.getString(R.string.empty_title))
        field.performTextReplacement(city.name)
        responses.trySend(Result.Success(listOf(city)))
        awaitText(city.country)
        compose.onNodeWithText(city.country).assertTextContains(city.name).performClick()
        forecasts.trySend(Result.Success(WeatherForecast(null, forecastDays)))
        repeat(2) { index ->
            if (index == 1) rotate()
            awaitText(compose.activity.getString(R.string.weather_now_unavailable))
            compose.onNodeWithText("Ahora").assertDoesNotExist()
            compose.onAllNodesWithText("°C", substring = true).assertCountEquals(3)
            forecastDays.forEach { awaitText(it.condition) }
            back.assertIsDisplayed()
        }
        assertEquals(listOf(city), selections)
    }

    @Test
    fun systemBackDuringLoadingAndErrorRestoresSearchWithoutId() {
        val location = Location("San Fernando del Valle de Catamarca", "Argentina & región")
        awaitText(compose.activity.getString(R.string.empty_title))
        field.performTextReplacement("San")
        responses.trySend(Result.Success(listOf(location)))
        for (attempt in 1..2) {
            awaitText(location.name)
            compose.onNodeWithText(location.name).performClick()
            awaitText(compose.activity.getString(R.string.forecast_loading))
            awaitText(location.name)
            awaitText(location.country)
            compose.waitUntil(5_000) { selections.size == attempt }
            if (attempt == 2) {
                forecasts.trySend(Result.Failure(NetworkError.Connectivity))
                awaitText(compose.activity.getString(R.string.forecast_error))
            }
            compose.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
            compose.waitUntil(5_000) { compose.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty() }
            field.assertTextContains("San")
        }
        assertEquals(listOf(location, location), selections)
        assertEquals(listOf("San"), calls)
    }

    @Test
    fun searchSurvivesRotationAcrossDebounceLoadingErrorAndSuccess() {
        awaitText(compose.activity.getString(R.string.empty_title))
        field.performTextReplacement(" Li ")
        rotate()
        field.assertTextContains(" Li ")
        awaitText(compose.activity.getString(R.string.search_loading))
        compose.waitUntil(5_000) { calls.isNotEmpty() }
        rotate()
        awaitText(compose.activity.getString(R.string.search_loading))
        responses.trySend(Result.Failure(NetworkError.Timeout))
        val error = compose.activity.getString(R.string.error_timeout)
        awaitText(error)
        rotate()
        awaitText(error)
        assertEquals(listOf("Li"), calls)
        compose.onNodeWithText(compose.activity.getString(R.string.retry)).performScrollTo().performClick()
        compose.waitUntil(5_000) { calls.size == 2 }
        responses.trySend(Result.Success(listOf(Location("Lima", "Perú"), Location("Lisboa", "Portugal"))))
        awaitText("Lima")
        rotate()
        field.assertTextContains(" Li ")
        awaitText("Lima")
        awaitText("Perú")
        awaitText("Lisboa")
        awaitText("Portugal")
        assertEquals(listOf("Li", "Li"), calls)
        field.performTextReplacement("xyz")
        responses.trySend(Result.Success(emptyList()))
        awaitText(compose.activity.getString(R.string.no_matches_title))
        val clear = compose.onNodeWithContentDescription(compose.activity.getString(R.string.clear_search))
        clear.assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp).performClick()
        awaitText(compose.activity.getString(R.string.empty_title))
        assertEquals(listOf("Li", "Li", "xyz"), calls)
    }
}

class SkyViewComponentTest {
    @get:Rule val compose = createComposeRule()
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun retryIsAccessibleAndCalledOncePerTap() {
        var retries = 0
        compose.setContent {
            SkyViewTheme {
                NetworkErrorCard(NetworkError.Connectivity, onRetry = { retries++ })
            }
        }
        compose.onNodeWithText(context.getString(R.string.error_title)).assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.error_connectivity)).assertIsDisplayed()
        val retry = compose.onNodeWithText(context.getString(R.string.retry))
        retry.assertHeightIsAtLeast(48.dp).assertWidthIsAtLeast(48.dp)
        repeat(2) {
            retry.performClick()
            compose.runOnIdle { assertEquals(it + 1, retries) }
        }
    }

    @Test
    fun largeForecastTextRemainsReachableInBothLayoutsAndThemes() {
        val dark = mutableStateOf(false)
        val landscape = mutableStateOf(false)
        val city = Location("San Fernando del Valle de Catamarca", "Argentina")
        val current = CurrentWeather(-10.5, "Lluvia intensa con tormentas eléctricas aisladas", null)
        val state = ForecastUiState(city, ForecastStatus.Success(WeatherForecast(current, forecastDays)))
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f, 2f)) {
                SkyViewTheme(dark.value) {
                    val size = if (landscape.value) Modifier.size(640.dp, 320.dp) else Modifier.size(320.dp, 640.dp)
                    Box(size) { ForecastScreen(state, {}, {}) }
                }
            }
        }
        for (night in listOf(false, true)) {
            for (wide in listOf(false, true)) {
                compose.runOnIdle {
                    dark.value = night
                    landscape.value = wide
                }
                val labels = listOf(city.name, city.country, "Ahora", "-10,5 °C", current.condition,
                    context.getString(R.string.forecast_title)) + forecastDays.map { it.condition }
                labels.forEach { label ->
                    compose.onNodeWithText(label, useUnmergedTree = true).performScrollTo().assertIsDisplayed()
                }
                compose.onNodeWithContentDescription(context.getString(R.string.forecast_back))
                    .assertIsDisplayed().assertHasClickAction().assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp)
            }
        }
    }

    @Test
    fun largeTextRemainsReachableInBothThemes() {
        val dark = mutableStateOf(false)
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 2f)) {
                SkyViewTheme(dark.value) { SearchScreen(SearchUiState(), {}, {}, {}) }
            }
        }
        for (night in listOf(false, true)) {
            compose.runOnIdle { dark.value = night }
            for (id in listOf(R.string.app_name, R.string.empty_title, R.string.empty_hint)) {
                compose.onNodeWithText(context.getString(id)).performScrollTo().assertIsDisplayed()
            }
        }
    }
}
