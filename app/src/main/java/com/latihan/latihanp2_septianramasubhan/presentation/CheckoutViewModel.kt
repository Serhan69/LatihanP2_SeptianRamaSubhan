package com.latihan.latihanp2_septianramasubhan.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.latihan.latihanp2_septianramasubhan.data.OrderRepositoryImpl
import com.latihan.latihanp2_septianramasubhan.domain.CheckoutResult
import com.latihan.latihanp2_septianramasubhan.domain.ProcessCheckoutUseCase
import com.latihan.latihanp2_septianramasubhan.domain.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CheckoutUiState(
    val products: List<Product> = emptyList(),
    val promoCode: String = "",
    val subtotal: Double = 0.0,
    val discount: Double = 0.0,
    val totalPayment: Double = 0.0,
    val checkoutResult: CheckoutResult? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val promoStatusMessage: String? = null
)

class CheckoutViewModel(
    private val processCheckoutUseCase: ProcessCheckoutUseCase = ProcessCheckoutUseCase(OrderRepositoryImpl())
) : ViewModel() {

    private val _uiState = MutableStateFlow(CheckoutUiState())
    val uiState: StateFlow<CheckoutUiState> = _uiState.asStateFlow()

    init {
        loadProducts()
    }

    fun loadProducts() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val repository = OrderRepositoryImpl()
                val products = repository.getProducts()
                _uiState.update { it.copy(products = products, isLoading = false) }
                calculateTotals()
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    fun updateQuantity(productId: String, delta: Int) {
        _uiState.update { state ->
            val updatedProducts = state.products.map { product ->
                if (product.id == productId) {
                    val newQty = maxOf(0, product.quantity + delta)
                    product.copy(quantity = newQty)
                } else {
                    product
                }
            }
            state.copy(products = updatedProducts)
        }
        calculateTotals()
    }

    fun onPromoCodeChanged(code: String) {
        _uiState.update { it.copy(promoCode = code, promoStatusMessage = null) }
        calculateTotals()
    }

    fun applyPromoCode() {
        viewModelScope.launch {
            val code = _uiState.value.promoCode
            val repo = OrderRepositoryImpl()
            val rate = repo.getDiscountRate(code)
            if (rate > 0.0) {
                _uiState.update { it.copy(promoStatusMessage = "Kode promo berhasil diterapkan! (${(rate * 100).toInt()}% Diskon)") }
            } else {
                _uiState.update { it.copy(promoStatusMessage = "Kode promo tidak valid.") }
            }
            calculateTotals()
        }
    }

    private fun calculateTotals() {
        viewModelScope.launch {
            val state = _uiState.value
            val subtotal = state.products.sumOf { it.price * it.quantity }
            val repo = OrderRepositoryImpl()
            val rate = repo.getDiscountRate(state.promoCode)
            val discount = subtotal * rate
            val totalPayment = maxOf(0.0, subtotal - discount)

            _uiState.update {
                it.copy(
                    subtotal = subtotal,
                    discount = discount,
                    totalPayment = totalPayment
                )
            }
        }
    }

    fun processCheckout() {
        viewModelScope.launch {
            val state = _uiState.value
            if (state.products.all { it.quantity == 0 }) {
                _uiState.update { it.copy(errorMessage = "Pilih minimal 1 produk untuk checkout!") }
                return@launch
            }
            try {
                val result = processCheckoutUseCase(state.products, state.promoCode)
                _uiState.update { it.copy(checkoutResult = result, errorMessage = null) }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    fun dismissResult() {
        _uiState.update { it.copy(checkoutResult = null) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
