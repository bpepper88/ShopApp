package com.bpepper.shopapp.feature.products.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.bpepper.shopapp.feature.products.presentation.detail.ProductDetailScreen
import com.bpepper.shopapp.feature.products.presentation.list.ProductListScreen

fun NavGraphBuilder.productsNavGraph(navController: NavController) {
    navigation<ProductsGraph>(startDestination = ProductList) {
        composable<ProductList> {
            ProductListScreen(
                onProductClick = { id -> navController.navigate(ProductDetail(id)) }
            )
        }
        composable<ProductDetail> { entry ->
            val route = entry.toRoute<ProductDetail>()
            ProductDetailScreen(
                productId = route.id,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
