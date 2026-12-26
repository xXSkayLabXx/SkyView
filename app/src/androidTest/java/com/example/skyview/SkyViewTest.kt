package com.example.skyview

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.test.platform.app.InstrumentationRegistry
import com.example.skyview.domain.NetworkError
import com.example.skyview.presentation.components.NetworkErrorCard
import com.example.skyview.presentation.launch.MainScreen
import com.example.skyview.presentation.theme.SkyViewTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SkyViewTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun mainSurvivesRotationAndBackDoesNotRevealSplash() {
        val title = compose.activity.getString(R.string.empty_title)
        compose.waitUntil(10_000) { compose.onAllNodesWithText(title).fetchSemanticsNodes().isNotEmpty() }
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
        compose.onNodeWithText(title).performScrollTo().assertIsDisplayed()
        compose.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        compose.waitUntil(5_000) {
            !compose.activityRule.scenario.state.isAtLeast(Lifecycle.State.STARTED)
        }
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
                SkyViewTheme(dark.value) { MainScreen() }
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
