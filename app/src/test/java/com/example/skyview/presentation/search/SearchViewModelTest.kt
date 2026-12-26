package com.example.skyview.presentation.search

import app.cash.turbine.test
import com.example.skyview.domain.Location
import com.example.skyview.domain.LocationRepository
import com.example.skyview.domain.NetworkError
import com.example.skyview.domain.Result
import com.example.skyview.domain.SearchLocationsUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {
    private val repository = mockk<LocationRepository>()
    private val matches = listOf(Location("Lima", "Peru"))
    private lateinit var model: SearchViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(StandardTestDispatcher())
        model = SearchViewModel(SearchLocationsUseCase(repository))
    }

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun shortInputNeverSearchesAndEquivalentInputKeepsDeadline() = runTest {
        coEvery { repository.search("Li") } returns Result.Success(matches)
        model.uiState.test {
            assertEquals(SearchUiState(), awaitItem())
            model.onQueryChange(" L ")
            assertEquals(SearchUiState(" L "), awaitItem())
            advanceTimeBy(400)
            model.onQueryChange("Li")
            assertEquals(SearchUiState("Li", SearchStatus.Loading), awaitItem())
            advanceTimeBy(200)
            model.onQueryChange(" Li ")
            assertEquals(SearchUiState(" Li ", SearchStatus.Loading), awaitItem())
            advanceTimeBy(99)
            runCurrent()
            coVerify(exactly = 0) { repository.search(any()) }
            advanceTimeBy(1)
            runCurrent()
            assertEquals(SearchUiState(" Li ", SearchStatus.Success(matches)), awaitItem())
            model.onQueryChange("Li")
            assertEquals(SearchUiState("Li", SearchStatus.Success(matches)), awaitItem())
            advanceTimeBy(500)
            coVerify(exactly = 1) { repository.search(any()) }
        }
    }

    @Test
    fun rapidEditsRestartDebounceAndEmptyListIsDistinctFromGuide() = runTest {
        coEvery { repository.search("Lim") } returns Result.Success(emptyList())
        model.onQueryChange("Li")
        advanceTimeBy(200)
        model.onQueryChange("Lim")
        advanceTimeBy(299)
        coVerify(exactly = 0) { repository.search(any()) }
        advanceTimeBy(1)
        runCurrent()
        assertEquals(SearchUiState("Lim", SearchStatus.NoMatches), model.uiState.value)
        model.onQueryChange("")
        assertEquals(SearchUiState(), model.uiState.value)
    }

    @Test
    fun retryIsImmediateAndRepeatedTapsCannotOverlap() = runTest {
        val retry = CompletableDeferred<Result<List<Location>>>()
        coEvery { repository.search("Li") } returns Result.Failure(NetworkError.Timeout) coAndThen {
            retry.await()
        }
        model.uiState.test {
            awaitItem()
            model.onQueryChange("Li")
            assertEquals(SearchStatus.Loading, awaitItem().status)
            advanceTimeBy(300)
            runCurrent()
            assertEquals(SearchStatus.Error(NetworkError.Timeout), awaitItem().status)
            model.retry()
            model.retry()
            runCurrent()
            assertEquals(SearchUiState("Li", SearchStatus.Loading), awaitItem())
            coVerify(exactly = 2) { repository.search("Li") }
            retry.complete(Result.Success(matches))
            runCurrent()
            assertEquals(SearchStatus.Success(matches), awaitItem().status)
        }
    }

    @Test
    fun shorteningCancelsPendingAndActiveSearches() = runTest {
        val cancelled = CompletableDeferred<Unit>()
        coEvery { repository.search("Lima") } coAnswers {
            try {
                awaitCancellation()
            } finally {
                cancelled.complete(Unit)
            }
        }
        model.onQueryChange("Li")
        advanceTimeBy(100)
        model.onQueryChange("")
        advanceTimeBy(500)
        coVerify(exactly = 0) { repository.search(any()) }
        model.onQueryChange("Lima")
        advanceTimeBy(301)
        model.onQueryChange("L")
        runCurrent()
        assertTrue(cancelled.isCompleted)
        assertEquals(SearchUiState("L"), model.uiState.value)
    }

    @Test
    fun staleResponsesCannotWinEvenWhenReturningToSameTerm() = runTest {
        for (late in listOf(Result.Success(matches), Result.Failure(NetworkError.Connectivity))) {
            val pending = CompletableDeferred<Result<List<Location>>>()
            coEvery { repository.search("Li") } coAnswers { pending.await() } andThen Result.Success(emptyList())
            model.onQueryChange("Li")
            advanceTimeBy(301)
            model.onQueryChange("Lim")
            model.onQueryChange("Li")
            pending.complete(late)
            runCurrent()
            assertEquals(SearchUiState("Li", SearchStatus.Loading), model.uiState.value)
            advanceTimeBy(301)
            assertEquals(SearchStatus.NoMatches, model.uiState.value.status)
            model.onQueryChange("")
            runCurrent()
        }
    }

    @Test
    fun collectorsCanChangeDuringDebounceLoadingAndSuccess() = runTest {
        val pending = CompletableDeferred<Result<List<Location>>>()
        coEvery { repository.search("Li") } coAnswers { pending.await() }
        model.onQueryChange("Li")
        advanceTimeBy(150)
        model.uiState.test { assertEquals(SearchStatus.Loading, awaitItem().status) }
        advanceTimeBy(150)
        runCurrent()
        coVerify(exactly = 1) { repository.search("Li") }
        model.uiState.test { assertEquals(SearchStatus.Loading, awaitItem().status) }
        pending.complete(Result.Success(matches))
        runCurrent()
        model.uiState.test { assertEquals(SearchStatus.Success(matches), awaitItem().status) }
        advanceTimeBy(400)
        coVerify(exactly = 1) { repository.search("Li") }
    }
}
