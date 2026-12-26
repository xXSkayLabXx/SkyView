package com.example.skyview.domain

sealed interface Result<out T> {
    data class Success<T>(val value: T) : Result<T>
    data class Failure(val error: NetworkError) : Result<Nothing>
}

sealed interface NetworkError {
    data object Configuration : NetworkError
    data object Connectivity : NetworkError
    data object Timeout : NetworkError
    data class Http(val status: Int) : NetworkError
    data object Decoding : NetworkError
    data object Unexpected : NetworkError
}
