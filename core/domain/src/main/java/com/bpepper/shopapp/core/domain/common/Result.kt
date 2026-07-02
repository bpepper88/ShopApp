package com.bpepper.shopapp.core.domain.common

sealed class Result<out T> {
    data object Loading : Result<Nothing>()
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val error: AppErrors) : Result<Nothing>()
}
