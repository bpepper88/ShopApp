package com.bpepper.shopapp.core.data.di

import com.bpepper.shopapp.core.data.repository.CartRepositoryImpl
import com.bpepper.shopapp.core.data.repository.ProductRepositoryImpl
import com.bpepper.shopapp.core.domain.repository.CartRepository
import com.bpepper.shopapp.core.domain.repository.ProductRepository
import org.koin.dsl.module

val dataModule = module {
    single<ProductRepository> { ProductRepositoryImpl(get(), get()) }
    single<CartRepository> { CartRepositoryImpl(get()) }
}
