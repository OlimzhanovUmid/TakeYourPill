package com.uolimzhanov.takeyourpill.core.domain

sealed interface DataError {
    enum class Database : DataError {
        NOT_FOUND,
        DISK_FULL,
        UNKNOWN
    }

    enum class Remote : DataError {
        REQUEST_TIMEOUT,
        SERVER_ERROR,
        UNKNOWN
    }
}
