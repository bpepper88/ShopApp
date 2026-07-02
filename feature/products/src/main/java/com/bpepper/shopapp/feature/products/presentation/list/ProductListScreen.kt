package com.bpepper.shopapp.feature.products.presentation.list

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.bpepper.shopapp.core.domain.common.AppErrors
import com.bpepper.shopapp.core.domain.model.Product
import com.bpepper.shopapp.core.ui.components.EmptyState
import com.bpepper.shopapp.core.ui.components.ErrorState
import com.bpepper.shopapp.core.ui.components.LoadingIndicator
import com.bpepper.shopapp.core.ui.components.SearchField
import com.bpepper.shopapp.core.ui.theme.ShopAppTheme
import com.bpepper.shopapp.feature.products.R
import com.bpepper.shopapp.feature.products.presentation.list.components.ProductCard
import com.bpepper.shopapp.feature.products.presentation.list.model.ProductListAction
import com.bpepper.shopapp.feature.products.presentation.list.model.ProductListEvent
import com.bpepper.shopapp.feature.products.presentation.list.model.ProductListUiState
import com.bpepper.shopapp.feature.products.presentation.toMessageRes
import org.koin.androidx.compose.koinViewModel

@SuppressLint("LocalContextGetResourceValueCall")
@Composable
fun ProductListScreen(
    onProductClick: (Int) -> Unit,
    viewModel: ProductListViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is ProductListEvent.NavigateToDetail -> onProductClick(event.id)
                is ProductListEvent.ShowAddedToCart ->
                    snackbarHostState.showSnackbar(
                        context.getString(R.string.product_added_to_cart, event.title)
                    )
            }
        }
    }

    ProductListContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onAction = viewModel::onAction
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProductListContent(
    uiState: ProductListUiState,
    snackbarHostState: SnackbarHostState,
    onAction: (ProductListAction) -> Unit
) {
    Scaffold(
        // No bottomBar here — the app-level Scaffold's bottom navigation already reserves the bottom gesture inset.
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
        topBar = { TopAppBar(title = { Text(stringResource(R.string.products_title)) }) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        val error = uiState.error
        val isSearchNoResults = uiState.searchQuery.isNotBlank() &&
            uiState.products.isEmpty() &&
            !uiState.isLoading &&
            error == null

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            SearchField(
                query = uiState.searchQuery,
                onQueryChange = { onAction(ProductListAction.SearchQueryChanged(it)) },
                placeholder = stringResource(R.string.products_search_hint)
            )

            when {
                uiState.isLoading && uiState.products.isEmpty() ->
                    LoadingIndicator(Modifier.weight(1f))

                error != null && uiState.products.isEmpty() ->
                    ErrorState(
                        message = stringResource(error.toMessageRes()),
                        onRetry = { onAction(ProductListAction.Retry) },
                        modifier = Modifier.weight(1f)
                    )

                isSearchNoResults ->
                    EmptyState(
                        message = stringResource(
                            R.string.products_search_no_results,
                            uiState.searchQuery
                        ),
                        modifier = Modifier.weight(1f)
                    )

                else -> LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    items(uiState.products, key = { it.id }) { product ->
                        ProductCard(
                            product = product,
                            onClick = { onAction(ProductListAction.ProductClicked(product.id)) },
                            onAddToCart = { onAction(ProductListAction.AddToCartClicked(product.id)) }
                        )
                    }
                }
            }
        }
    }
}

private val previewProducts = listOf(
    Product(1, "Blue Backpack", 49.99, "A sturdy backpack.", "bags", "", 4.2, 120),
    Product(2, "Red Sneakers", 79.99, "Comfortable running shoes.", "shoes", "", 4.5, 340),
    Product(3, "Denim Jacket", 89.99, "Classic denim jacket.", "clothing", "", 4.0, 58)
)

@Preview(showBackground = true)
@Composable
private fun ProductListContentLoadingPreview() {
    ShopAppTheme {
        ProductListContent(
            uiState = ProductListUiState(isLoading = true),
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProductListContentSuccessPreview() {
    ShopAppTheme {
        ProductListContent(
            uiState = ProductListUiState(isLoading = false, products = previewProducts),
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProductListContentErrorPreview() {
    ShopAppTheme {
        ProductListContent(
            uiState = ProductListUiState(isLoading = false, error = AppErrors.Product.FetchFailed),
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProductListContentNoResultsPreview() {
    ShopAppTheme {
        ProductListContent(
            uiState = ProductListUiState(isLoading = false, searchQuery = "xyz"),
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {}
        )
    }
}
