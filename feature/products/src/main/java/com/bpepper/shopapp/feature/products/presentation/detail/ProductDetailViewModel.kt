package com.bpepper.shopapp.feature.products.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bpepper.shopapp.core.domain.common.Result
import com.bpepper.shopapp.core.domain.usecase.AddToCartUseCase
import com.bpepper.shopapp.core.domain.usecase.GetProductDetailUseCase
import com.bpepper.shopapp.feature.products.presentation.detail.model.ProductDetailAction
import com.bpepper.shopapp.feature.products.presentation.detail.model.ProductDetailEvent
import com.bpepper.shopapp.feature.products.presentation.detail.model.ProductDetailUiState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class ProductDetailViewModel(
    private val productId: Int,
    private val getProductDetail: GetProductDetailUseCase,
    private val addToCart: AddToCartUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductDetailUiState())
    val uiState: StateFlow<ProductDetailUiState> = _uiState.asStateFlow()

    private val _events = Channel<ProductDetailEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        loadProduct()
    }

    fun onAction(action: ProductDetailAction) {
        when (action) {
            ProductDetailAction.Retry -> loadProduct()
            ProductDetailAction.AddToCartClicked -> addProductToCart()
            ProductDetailAction.NavigateBackClicked -> emitEvent(ProductDetailEvent.NavigateBack)
        }
    }

    private fun loadProduct() {
        viewModelScope.launch {
            getProductDetail(productId).collect { result ->
                _uiState.value = when (result) {
                    Result.Loading -> _uiState.value.copy(isLoading = true, error = null)
                    is Result.Success -> ProductDetailUiState(isLoading = false, product = result.data)
                    is Result.Error -> _uiState.value.copy(
                        isLoading = false,
                        error = result.error
                    )
                }
            }
        }
    }

    private fun addProductToCart() {
        viewModelScope.launch {
            addToCart(productId)
            _events.send(ProductDetailEvent.ShowAddedToCart)
        }
    }

    private fun emitEvent(event: ProductDetailEvent) {
        viewModelScope.launch { _events.send(event) }
    }
}
