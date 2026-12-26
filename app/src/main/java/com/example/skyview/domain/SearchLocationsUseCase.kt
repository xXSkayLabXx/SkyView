package com.example.skyview.domain

import javax.inject.Inject

class SearchLocationsUseCase @Inject constructor(private val repository: LocationRepository) {
    suspend operator fun invoke(query: String): Result<List<Location>> = repository.search(query)
}
