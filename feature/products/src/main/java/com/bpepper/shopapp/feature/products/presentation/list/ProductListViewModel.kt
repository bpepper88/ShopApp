package com.bpepper.shopapp.feature.products.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bpepper.shopapp.core.domain.common.Result
import com.bpepper.shopapp.core.domain.model.Product
import com.bpepper.shopapp.core.domain.usecase.AddToCartUseCase
import com.bpepper.shopapp.core.domain.usecase.GetProductsUseCase
import com.bpepper.shopapp.core.domain.usecase.SearchProductsUseCase
import com.bpepper.shopapp.feature.products.presentation.list.model.ProductListAction
import com.bpepper.shopapp.feature.products.presentation.list.model.ProductListEvent
import com.bpepper.shopapp.feature.products.presentation.list.model.ProductListUiState
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class ProductListViewModel(
    private val getProducts: GetProductsUseCase,
    private val addToCart: AddToCartUseCase,
    private val searchProducts: SearchProductsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductListUiState())
    val uiState: StateFlow<ProductListUiState> = _uiState.asStateFlow()

    private val _events = Channel<ProductListEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    /** Latest successfully-fetched catalogue, unfiltered. */
    private val _allProducts = MutableStateFlow<List<Product>>(emptyList())

    /** Updated synchronously on every keystroke */
    private val _searchQuery = MutableStateFlow("")

    init {
        loadProducts()
        observeFilteredProducts()
    }

    fun onAction(action: ProductListAction) {
        when (action) {
            ProductListAction.Retry -> loadProducts()
            is ProductListAction.ProductClicked -> emitEvent(ProductListEvent.NavigateToDetail(action.id))
            is ProductListAction.AddToCartClicked -> addProductToCart(action.id)
            is ProductListAction.SearchQueryChanged -> updateSearchQuery(action.query)
        }
    }

    private fun loadProducts() {
        viewModelScope.launch {
            getProducts().collect { result ->
                when (result) {
                    Result.Loading -> _uiState.update { it.copy(isLoading = true, error = null) }
                    is Result.Success -> {
                        _allProducts.value = result.data
                        _uiState.update { it.copy(isLoading = false, error = null) }
                    }
                    is Result.Error -> _uiState.update { it.copy(isLoading = false, error = result.error) }
                }
            }
        }
    }

    private fun observeFilteredProducts() {
        viewModelScope.launch {
            combine(
                _allProducts,
                _searchQuery
                    .debounce { query -> if (query.isEmpty()) 0L else SEARCH_DEBOUNCE_MS }
                    .distinctUntilChanged()
            ) { products, query -> searchProducts(products, query) }
                .collect { filtered -> _uiState.update { it.copy(products = filtered) } }
        }
    }

    private fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        _uiState.update { it.copy(searchQuery = query) }
    }

    private fun addProductToCart(id: Int) {
        viewModelScope.launch {
            addToCart(id)
            val title = _uiState.value.products.firstOrNull { it.id == id }?.title.orEmpty()
            _events.send(ProductListEvent.ShowAddedToCart(title))
        }
    }

    private fun emitEvent(event: ProductListEvent) {
        viewModelScope.launch { _events.send(event) }
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 300L
    }
}
