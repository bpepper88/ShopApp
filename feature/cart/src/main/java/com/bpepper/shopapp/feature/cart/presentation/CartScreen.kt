package com.bpepper.shopapp.feature.cart.presentation

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bpepper.shopapp.core.domain.model.CartItem
import com.bpepper.shopapp.core.domain.model.Product
import com.bpepper.shopapp.core.ui.components.EmptyState
import com.bpepper.shopapp.core.ui.components.LoadingIndicator
import com.bpepper.shopapp.core.ui.components.formatPrice
import com.bpepper.shopapp.core.ui.theme.ShopAppTheme
import com.bpepper.shopapp.feature.cart.R
import com.bpepper.shopapp.feature.cart.presentation.components.CartLineRow
import com.bpepper.shopapp.feature.cart.presentation.components.CheckoutBar
import com.bpepper.shopapp.feature.cart.presentation.model.CartAction
import com.bpepper.shopapp.feature.cart.presentation.model.CartEvent
import com.bpepper.shopapp.feature.cart.presentation.model.CartUiState
import org.koin.androidx.compose.koinViewModel

@SuppressLint("LocalContextGetResourceValueCall")
@Composable
fun CartScreen(
    viewModel: CartViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is CartEvent.OrderPlaced ->
                    snackbarHostState.showSnackbar(
                        context.getString(R.string.cart_order_placed, formatPrice(event.total))
                    )
            }
        }
    }

    CartContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onAction = viewModel::onAction
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CartContent(
    uiState: CartUiState,
    snackbarHostState: SnackbarHostState,
    onAction: (CartAction) -> Unit
) {
    Scaffold(
        // No system bottom inset here — the app-level Scaffold's bottom navigation already
        // reserves it. When the basket has items, CheckoutBar itself provides the clearance;
        // reserving the gesture inset again on top of either would leave a gap above the bar.
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.cart_title)) },
                actions = {
                    if (uiState.items.isNotEmpty()) {
                        IconButton(onClick = { onAction(CartAction.Clear) }) {
                            Icon(
                                Icons.Filled.DeleteOutline,
                                contentDescription = stringResource(R.string.cart_clear_cd)
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (uiState.items.isNotEmpty()) {
                CheckoutBar(
                    totalPrice = uiState.totalPrice,
                    totalQuantity = uiState.totalQuantity,
                    onCheckout = { onAction(CartAction.Checkout) }
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        when {
            uiState.isLoading -> LoadingIndicator(Modifier.padding(padding))
            uiState.isEmpty -> EmptyState(
                message = stringResource(R.string.cart_empty),
                modifier = Modifier.padding(padding)
            )
            else -> LazyColumn(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(padding)
            ) {
                items(uiState.items, key = { it.product.id }) { item ->
                    CartLineRow(
                        item = item,
                        onIncrement = { onAction(CartAction.Increment(item.product.id)) },
                        onDecrement = { onAction(CartAction.Decrement(item.product.id)) },
                        onRemove = { onAction(CartAction.Remove(item.product.id)) }
                    )
                }
            }
        }
    }
}

private val previewCartItems = listOf(
    CartItem(
        product = Product(1, "Blue Backpack", 49.99, "A sturdy backpack.", "bags", "", 4.2, 120),
        quantity = 2
    ),
    CartItem(
        product = Product(2, "Red Sneakers", 79.99, "Comfortable shoes.", "shoes", "", 4.5, 340),
        quantity = 1
    )
)

@Preview(showBackground = true)
@Composable
private fun CartContentLoadingPreview() {
    ShopAppTheme {
        CartContent(
            uiState = CartUiState(isLoading = true),
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CartContentEmptyPreview() {
    ShopAppTheme {
        CartContent(
            uiState = CartUiState(isLoading = false),
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CartContentSuccessPreview() {
    ShopAppTheme {
        CartContent(
            uiState = CartUiState(
                isLoading = false,
                items = previewCartItems,
                totalQuantity = previewCartItems.sumOf { it.quantity },
                totalPrice = previewCartItems.sumOf { it.lineTotal }
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {}
        )
    }
}
