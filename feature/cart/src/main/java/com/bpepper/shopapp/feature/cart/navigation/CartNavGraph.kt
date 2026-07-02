package com.bpepper.shopapp.feature.cart.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.bpepper.shopapp.feature.cart.presentation.CartScreen

fun NavGraphBuilder.cartNavGraph() {
    navigation<CartGraph>(startDestination = Cart) {
        composable<Cart> {
            CartScreen()
        }
    }
}
