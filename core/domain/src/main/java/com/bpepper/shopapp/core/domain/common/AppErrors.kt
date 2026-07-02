package com.bpepper.shopapp.core.domain.common


sealed class AppErrors {
    sealed class Product : AppErrors() {
        data object NotFound : Product()
        data object FetchFailed : Product()
        data object NetworkError : Product()
    }
}
