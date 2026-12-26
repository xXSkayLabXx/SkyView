package com.example.skyview.domain

interface LocationRepository {
    suspend fun search(query: String): Result<List<Location>>
}
