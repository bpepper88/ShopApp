package com.bpepper.shopapp.feature.products.navigation

import kotlinx.serialization.Serializable

/** Nested graph that owns the product list and detail destinations. */
@Serializable
data object ProductsGraph

@Serializable
data object ProductList

@Serializable
data class ProductDetail(val id: Int)
