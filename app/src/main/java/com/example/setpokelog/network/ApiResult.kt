package com.example.setpokelog.network

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>

    data class HttpError(val code: Int) : ApiResult<Nothing>

    data class UnexpectedError(
        val cause: Exception
    ) : ApiResult<Nothing>

    object NetworkError : ApiResult<Nothing>
    object EmptyBody : ApiResult<Nothing>
}
