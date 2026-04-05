package com.uolimzhanov.takeyourpill.core.domain

typealias EmptyResult<E> = Result<Unit, E>

sealed interface Result<out D, out E : DataError> {
    data class Success<out D>(val data: D) : Result<D, Nothing>
    data class Error<out E : DataError>(val error: E) : Result<Nothing, E>
}

inline fun <T, E : DataError> Result<T, E>.onSuccess(action: (T) -> Unit): Result<T, E> {
    return also { if (it is Result.Success) action(it.data) }
}

inline fun <T, E : DataError> Result<T, E>.onError(action: (E) -> Unit): Result<T, E> {
    return also { if (it is Result.Error) action(it.error) }
}

inline fun <T, E : DataError, R> Result<T, E>.map(transform: (T) -> R): Result<R, E> {
    return when (this) {
        is Result.Success -> Result.Success(transform(data))
        is Result.Error -> this
    }
}
