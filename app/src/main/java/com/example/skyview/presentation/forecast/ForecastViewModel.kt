package com.example.skyview.presentation.forecast

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.skyview.domain.GetForecastUseCase
import com.example.skyview.domain.Location
import com.example.skyview.domain.NetworkError
import com.example.skyview.domain.Result
import com.example.skyview.domain.WeatherForecast
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
data class ForecastDetail(val name: String, val country: String, val id: Long? = null) {
    fun toLocation() = Location(name, country, id)
}

data class ForecastUiState(
    val location: Location,
    val status: ForecastStatus = ForecastStatus.Loading
)

sealed interface ForecastStatus {
    data object Loading : ForecastStatus
    data class Success(val forecast: WeatherForecast) : ForecastStatus
    data class Error(val reason: NetworkError) : ForecastStatus
}

@HiltViewModel
class ForecastViewModel internal constructor(
    private val location: Location,
    private val getForecast: GetForecastUseCase
) : ViewModel() {
    @Inject
    constructor(handle: SavedStateHandle, getForecast: GetForecastUseCase) :
        this(handle.toRoute<ForecastDetail>().toLocation(), getForecast)

    private val state = MutableStateFlow(ForecastUiState(location))
    val uiState = state.asStateFlow()

    init {
        load()
    }

    fun retry() {
        if (state.value.status is ForecastStatus.Error) load()
    }

    private fun load() {
        state.value = ForecastUiState(location)
        viewModelScope.launch {
            val status = when (val result = getForecast(location)) {
                is Result.Success -> ForecastStatus.Success(result.value)
                is Result.Failure -> ForecastStatus.Error(result.error)
            }
            state.value = ForecastUiState(location, status)
        }
    }
}
