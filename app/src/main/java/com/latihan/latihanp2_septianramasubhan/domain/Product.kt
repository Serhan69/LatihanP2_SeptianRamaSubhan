package com.latihan.latihanp2_septianramasubhan.domain

data class Product(
    val id: String,
    val name: String,
    val price: Double,
    val quantity: Int = 0
)

data class CheckoutResult(
    val items: List<Product>,
    val subtotal: Double,
    val discount: Double,
    val promoCode: String,
    val totalPayment: Double
)
