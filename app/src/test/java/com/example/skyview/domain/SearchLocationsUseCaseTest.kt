package com.example.skyview.domain

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SearchLocationsUseCaseTest {
    @Test
    fun forwardsQueryAndReturnsEachRepositoryOutcome() = runTest {
        val repository = mockk<LocationRepository>()
        val search = SearchLocationsUseCase(repository)
        val outcomes = listOf(
            Result.Success(listOf(Location("Lima", "Peru"))),
            Result.Success(emptyList()),
            Result.Failure(NetworkError.Timeout)
        )
        coEvery { repository.search("Lima") } returnsMany outcomes

        for (outcome in outcomes) assertEquals(outcome, search("Lima"))
        coVerify(exactly = outcomes.size) { repository.search("Lima") }
    }
}
