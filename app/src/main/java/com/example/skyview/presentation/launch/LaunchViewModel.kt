package com.example.skyview.presentation.launch

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class LaunchUiState(val progress: Float = 0f) {
    val complete: Boolean get() = progress >= 1f
}

@HiltViewModel
class LaunchViewModel @Inject constructor() : ViewModel() {
    private val state = MutableStateFlow(LaunchUiState())
    val uiState = state.asStateFlow()
    private var startedAt: Long? = null

    fun onFrame(frameMillis: Long, motionEnabled: Boolean) {
        if (state.value.complete) return
        val start = startedAt ?: frameMillis.also { startedAt = it }
        val progress = if (motionEnabled) {
            ((frameMillis - start) / DURATION_MS).coerceIn(state.value.progress, 1f)
        } else {
            1f
        }
        state.value = LaunchUiState(progress)
    }

    private companion object {
        const val DURATION_MS = 900f
    }
}
