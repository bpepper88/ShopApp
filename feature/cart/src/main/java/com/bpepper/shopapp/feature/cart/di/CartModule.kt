package com.bpepper.shopapp.feature.cart.di

import com.bpepper.shopapp.core.domain.usecase.ClearCartUseCase
import com.bpepper.shopapp.core.domain.usecase.ObserveCartCountUseCase
import com.bpepper.shopapp.core.domain.usecase.ObserveCartUseCase
import com.bpepper.shopapp.core.domain.usecase.RemoveFromCartUseCase
import com.bpepper.shopapp.core.domain.usecase.UpdateCartQuantityUseCase
import com.bpepper.shopapp.feature.cart.presentation.CartViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val cartModule = module {
    factory { ObserveCartUseCase(get()) }
    factory { ObserveCartCountUseCase(get()) }
    factory { UpdateCartQuantityUseCase(get()) }
    factory { RemoveFromCartUseCase(get()) }
    factory { ClearCartUseCase(get()) }

    viewModel { CartViewModel(get(), get(), get(), get()) }
}
