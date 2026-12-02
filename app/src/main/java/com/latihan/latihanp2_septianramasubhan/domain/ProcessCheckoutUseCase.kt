package com.latihan.latihanp2_septianramasubhan.domain

class ProcessCheckoutUseCase(
    private val repository: OrderRepository
) {
    suspend operator fun invoke(products: List<Product>, promoCode: String): CheckoutResult {
        val subtotal = products.sumOf { it.price * it.quantity }
        val discountRate = repository.getDiscountRate(promoCode)
        val discount = subtotal * discountRate
        val totalPayment = maxOf(0.0, subtotal - discount)

        return CheckoutResult(
            items = products.filter { it.quantity > 0 },
            subtotal = subtotal,
            discount = discount,
            promoCode = promoCode.trim(),
            totalPayment = totalPayment
        )
    }
}
