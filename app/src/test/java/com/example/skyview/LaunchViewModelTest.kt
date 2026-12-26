package com.example.skyview

import app.cash.turbine.test
import com.example.skyview.presentation.launch.LaunchViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LaunchViewModelTest {
    @Test
    fun retainsElapsedTimeAcrossCollectorsAndCompletesOnlyOnce() = runTest {
        val model = LaunchViewModel()
        model.uiState.test {
            assertEquals(0f, awaitItem().progress)
            model.onFrame(currentTime, true)
            advanceTimeBy(450)
            model.onFrame(currentTime, true)
            assertEquals(0.5f, awaitItem().progress)
        }
        advanceTimeBy(500)
        model.uiState.test {
            assertEquals(0.5f, awaitItem().progress)
            model.onFrame(currentTime, true)
            assertTrue(awaitItem().complete)
            model.onFrame(currentTime, true)
            expectNoEvents()
        }
    }

    @Test
    fun disabledAnimationsCompleteImmediately() = runTest {
        val model = LaunchViewModel()
        model.onFrame(currentTime, false)
        assertTrue(model.uiState.value.complete)
    }
}
