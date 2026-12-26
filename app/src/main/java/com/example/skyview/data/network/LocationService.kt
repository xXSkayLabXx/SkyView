package com.example.skyview.data.network

import com.example.skyview.domain.Location
import kotlinx.serialization.Serializable
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface LocationService {
    @GET("search.json")
    suspend fun search(@Query("q") query: String): Response<List<LocationDto>>
}

@Serializable
data class LocationDto(val name: String, val country: String, val id: Long? = null) {
    fun toDomain() = Location(name, country, id)
}
