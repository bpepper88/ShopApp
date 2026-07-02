package com.bpepper.shopapp.core.datasource.remote.mapper

import com.bpepper.shopapp.core.datasource.remote.dto.ProductDto
import com.bpepper.shopapp.core.domain.model.Product

fun ProductDto.toDomain(): Product = Product(
    id = id,
    title = title,
    price = price,
    description = description,
    category = category,
    imageUrl = imageUrl,
    rating = rating.rate,
    ratingCount = rating.count
)
