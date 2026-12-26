package com.example.skyview

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.test.platform.app.InstrumentationRegistry
import com.example.skyview.di.LocationModule
import com.example.skyview.domain.Location
import com.example.skyview.domain.LocationRepository
import com.example.skyview.domain.NetworkError
import com.example.skyview.domain.Result
import com.example.skyview.presentation.components.NetworkErrorCard
import com.example.skyview.presentation.search.SearchScreen
import com.example.skyview.presentation.search.SearchUiState
import com.example.skyview.presentation.theme.SkyViewTheme
import dagger.hilt.android.testing.BindValue
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.UninstallModules
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.coroutines.channels.Channel
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@HiltAndroidTest
@UninstallModules(LocationModule::class)
class SkyViewTest {
    private val calls = CopyOnWriteArrayList<String>()
    private val responses = Channel<Result<List<Location>>>(Channel.UNLIMITED)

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
        compose.onNodeWithText(context.getString(R.string.error_connectivity)).assertIsDisplayed()
        val retry = compose.onNodeWithText(context.getString(R.string.retry))
        retry.assertHeightIsAtLeast(48.dp).assertWidthIsAtLeast(48.dp)
        repeat(2) {
            retry.performClick()
            compose.runOnIdle { assertEquals(it + 1, retries) }
        }
    }

    @Test
    fun largeTextRemainsReachableInBothThemes() {
        val dark = mutableStateOf(false)
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 2f)) {
                SkyViewTheme(dark.value) { SearchScreen(SearchUiState(), {}, {}) }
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
