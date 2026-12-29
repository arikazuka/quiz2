package com.kalata.groceries.data.repository

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>
    data class Failure(val error: LoadError) : ApiResult<Nothing>
}

enum class LoadError {
    /** The server could not be reached. */
    NETWORK,

    /** The server answered with an error status or with JSON the app cannot read. */
    SERVER,
}
