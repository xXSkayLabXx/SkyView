package com.example.skyview.data

import com.example.skyview.data.network.LocationService
import com.example.skyview.data.network.safeRequest
import com.example.skyview.domain.Location
import com.example.skyview.domain.LocationRepository
import com.example.skyview.domain.Result
import javax.inject.Inject

class WeatherLocationRepository @Inject constructor(
    private val service: LocationService
) : LocationRepository {
    override suspend fun search(query: String): Result<List<Location>> =
        when (val result = safeRequest { service.search(query) }) {
            is Result.Success -> Result.Success(result.value.map { it.toDomain() })
            is Result.Failure -> result
        }
}
