package com.example.skyview.di

import com.example.skyview.data.WeatherForecastRepository
import com.example.skyview.data.network.ForecastService
import com.example.skyview.domain.ForecastRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
abstract class ForecastModule {
    @Binds
    abstract fun repository(repository: WeatherForecastRepository): ForecastRepository

    companion object {
        @Provides
        fun service(retrofit: Retrofit): ForecastService = retrofit.create(ForecastService::class.java)
    }
}
