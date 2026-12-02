package com.latihan.latihanp2_septianramasubhan.domain

interface OrderRepository {
    suspend fun getProducts(): List<Product>
    suspend fun getDiscountRate(promoCode: String): Double
}
