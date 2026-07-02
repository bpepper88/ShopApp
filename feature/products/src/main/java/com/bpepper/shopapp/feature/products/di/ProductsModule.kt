package com.bpepper.shopapp.feature.products.di

import com.bpepper.shopapp.core.domain.usecase.AddToCartUseCase
import com.bpepper.shopapp.core.domain.usecase.GetProductDetailUseCase
import com.bpepper.shopapp.core.domain.usecase.GetProductsUseCase
import com.bpepper.shopapp.core.domain.usecase.SearchProductsUseCase
import com.bpepper.shopapp.feature.products.presentation.detail.ProductDetailViewModel
import com.bpepper.shopapp.feature.products.presentation.list.ProductListViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val productsModule = module {
    factory { GetProductsUseCase(get()) }
    factory { GetProductDetailUseCase(get()) }
    factory { AddToCartUseCase(get()) }
    factory { SearchProductsUseCase() }

    viewModel { ProductListViewModel(get(), get(), get()) }
    viewModel { (productId: Int) -> ProductDetailViewModel(productId, get(), get()) }
}
