package com.bpepper.shopapp.core.datasource.local.mapper

import com.bpepper.shopapp.core.datasource.local.entity.ProductEntity
import com.bpepper.shopapp.core.domain.model.Product

fun Product.toEntity() = ProductEntity(
    id = id,
    title = title,
    price = price,
    description = description,
    category = category,
    imageUrl = imageUrl,
    rating = rating,
    ratingCount = ratingCount
)

fun ProductEntity.toDomain() = Product(
    id = id,
    title = title,
    price = price,
    description = description,
    category = category,
    imageUrl = imageUrl,
    rating = rating,
    ratingCount = ratingCount
)
