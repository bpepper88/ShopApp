package com.bpepper.shopapp.feature.cart.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bpepper.shopapp.core.domain.usecase.ClearCartUseCase
import com.bpepper.shopapp.core.domain.usecase.ObserveCartUseCase
import com.bpepper.shopapp.core.domain.usecase.RemoveFromCartUseCase
import com.bpepper.shopapp.core.domain.usecase.UpdateCartQuantityUseCase
import com.bpepper.shopapp.feature.cart.presentation.model.CartAction
import com.bpepper.shopapp.feature.cart.presentation.model.CartEvent
import com.bpepper.shopapp.feature.cart.presentation.model.CartUiState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CartViewModel(
    observeCart: ObserveCartUseCase,
    private val updateQuantity: UpdateCartQuantityUseCase,
    private val removeFromCart: RemoveFromCartUseCase,
    private val clearCart: ClearCartUseCase
) : ViewModel() {

    val uiState: StateFlow<CartUiState> = observeCart()
        .map { cart ->
            CartUiState(
                isLoading = false,
                items = cart.items,
                totalQuantity = cart.totalQuantity,
                totalPrice = cart.totalPrice
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CartUiState()
        )

    private val _events = Channel<CartEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onAction(action: CartAction) {
        when (action) {
            is CartAction.Increment -> changeQuantity(action.productId, +1)
            is CartAction.Decrement -> changeQuantity(action.productId, -1)
            is CartAction.Remove -> viewModelScope.launch { removeFromCart(action.productId) }
            CartAction.Clear -> viewModelScope.launch { clearCart() }
            CartAction.Checkout -> checkout()
        }
    }

    private fun changeQuantity(productId: Int, delta: Int) {
        val current = uiState.value.items.firstOrNull { it.product.id == productId } ?: return
        viewModelScope.launch { updateQuantity(productId, current.quantity + delta) }
    }

    private fun checkout() {
        val total = uiState.value.totalPrice
        viewModelScope.launch {
            clearCart()
            _events.send(CartEvent.OrderPlaced(total))
        }
    }
}
