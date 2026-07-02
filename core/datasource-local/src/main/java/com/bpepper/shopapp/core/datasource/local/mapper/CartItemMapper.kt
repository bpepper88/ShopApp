package com.bpepper.shopapp.core.datasource.local.mapper

import com.bpepper.shopapp.core.datasource.local.entity.CartItemWithProduct
import com.bpepper.shopapp.core.domain.model.CartItem

fun CartItemWithProduct.toDomain() = CartItem(
    product = product.toDomain(),
    quantity = quantity
)
