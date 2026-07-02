package com.bpepper.shopapp.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.bpepper.shopapp.R
import com.bpepper.shopapp.core.domain.usecase.ObserveCartCountUseCase
import com.bpepper.shopapp.feature.cart.navigation.CartGraph
import com.bpepper.shopapp.feature.cart.navigation.cartNavGraph
import com.bpepper.shopapp.feature.products.navigation.ProductsGraph
import com.bpepper.shopapp.feature.products.navigation.productsNavGraph
import org.koin.compose.koinInject

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val observeCartCount: ObserveCartCountUseCase = koinInject()
    val cartCount by observeCartCount().collectAsStateWithLifecycle(initialValue = 0)

    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = currentBackStackEntry?.destination

    Scaffold(
        // No topBar here — each screen owns its own TopAppBar
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal),
        bottomBar = {
            ShopBottomBar(
                currentDestination = currentDestination,
                cartCount = cartCount,
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = ProductsGraph,
            modifier = Modifier.padding(padding)
        ) {
            productsNavGraph(navController)
            cartNavGraph()
        }
    }
}

@Composable
private fun ShopBottomBar(
    currentDestination: NavDestination?,
    cartCount: Int,
    onNavigate: (Any) -> Unit
) {
    NavigationBar {
        NavigationBarItem(
            selected = currentDestination.isOn(::isProducts),
            onClick = { onNavigate(ProductsGraph) },
            icon = { Icon(Icons.Outlined.Storefront, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_shop)) }
        )
        NavigationBarItem(
            selected = currentDestination.isOn(::isCart),
            onClick = { onNavigate(CartGraph) },
            icon = {
                BadgedBox(
                    badge = { if (cartCount > 0) Badge { Text(cartCount.toString()) } }
                ) {
                    Icon(Icons.Filled.ShoppingCart, contentDescription = null)
                }
            },
            label = { Text(stringResource(R.string.nav_basket)) }
        )
    }
}

private fun isProducts(destination: NavDestination): Boolean =
    destination.hasRoute(ProductsGraph::class)

private fun isCart(destination: NavDestination): Boolean =
    destination.hasRoute(CartGraph::class)

private fun NavDestination?.isOn(match: (NavDestination) -> Boolean): Boolean =
    this?.hierarchy?.any(match) == true
