package com.example.skyview.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skyview.domain.Location
import com.example.skyview.domain.NetworkError
import com.example.skyview.domain.Result
import com.example.skyview.domain.SearchLocationsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

data class SearchUiState(
    val query: String = "",
    val status: SearchStatus = SearchStatus.Guide
)

sealed interface SearchStatus {
    data object Guide : SearchStatus
    data object NoMatches : SearchStatus
    data object Loading : SearchStatus
    data class Success(val locations: List<Location>) : SearchStatus
    data class Error(val reason: NetworkError) : SearchStatus
}

private data class SearchAttempt(val term: String, val id: Long, val retry: Boolean) {
    val eligible = term.codePointCount(0, term.length) >= 2
}

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchViewModel @Inject constructor(search: SearchLocationsUseCase) : ViewModel() {
    private val state = MutableStateFlow(SearchUiState())
    val uiState = state.asStateFlow()

    private val attempts = Channel<SearchAttempt>(Channel.UNLIMITED)
    private var currentId = 0L

    init {
        viewModelScope.launch {
            attempts.receiveAsFlow()
                .distinctUntilChanged { previous, next -> !next.retry && previous.term == next.term }
                .debounce { if (it.retry || !it.eligible) 0L else 300L }
                .flatMapLatest { attempt ->
                    flow {
                        if (attempt.eligible && attempt.id == currentId) {
                            emit(attempt.id to search(attempt.term).toStatus())
                        }
                    }
                }
                .collect { (id, status) ->
                    // An earlier request may finish while the next edit is still debouncing.
                    if (id == currentId) state.value = state.value.copy(status = status)
                }
        }
    }

    fun onQueryChange(query: String) = submit(query, retry = false)

    fun retry() {
        if (state.value.status is SearchStatus.Error) submit(state.value.query, retry = true)
    }

    private fun submit(query: String, retry: Boolean) {
        val term = query.trim()
        val changed = retry || term != state.value.query.trim()
        if (changed) currentId++
        val attempt = SearchAttempt(term, currentId, retry)
        val status = when {
            !changed -> state.value.status
            !attempt.eligible -> SearchStatus.Guide
            else -> SearchStatus.Loading
        }
        state.value = SearchUiState(query, status)
        attempts.trySend(attempt)
    }
}

private fun Result<List<Location>>.toStatus(): SearchStatus = when (this) {
    is Result.Failure -> SearchStatus.Error(error)
    is Result.Success -> if (value.isEmpty()) SearchStatus.NoMatches else SearchStatus.Success(value)
}
