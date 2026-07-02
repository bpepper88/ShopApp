package com.bpepper.shopapp.core.datasource.local.entity

import androidx.room.Embedded

/**
 * Result of joining a basket line with its cached product row.
 */
data class CartItemWithProduct(
    @Embedded val product: ProductEntity,
    val quantity: Int
)
