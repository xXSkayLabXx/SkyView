package com.example.skyview.di

import com.example.skyview.data.WeatherLocationRepository
import com.example.skyview.data.network.LocationService
import com.example.skyview.domain.LocationRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
abstract class LocationModule {
    @Binds
    abstract fun repository(repository: WeatherLocationRepository): LocationRepository

    companion object {
        @Provides
        fun service(retrofit: Retrofit): LocationService = retrofit.create(LocationService::class.java)
    }
}
