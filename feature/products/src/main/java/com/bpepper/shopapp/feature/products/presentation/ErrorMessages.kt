package com.bpepper.shopapp.feature.products.presentation

import androidx.annotation.StringRes
import com.bpepper.shopapp.core.domain.common.AppErrors
import com.bpepper.shopapp.feature.products.R

/* Domain errors to a localized string resource */
@StringRes
fun AppErrors.toMessageRes(): Int = when (this) {
    AppErrors.Product.NotFound -> R.string.error_product_not_found
    AppErrors.Product.FetchFailed -> R.string.error_products_fetch_failed
    AppErrors.Product.NetworkError -> R.string.error_network
}
