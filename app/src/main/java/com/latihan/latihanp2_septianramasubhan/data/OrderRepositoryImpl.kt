package com.latihan.latihanp2_septianramasubhan.data

import com.latihan.latihanp2_septianramasubhan.domain.OrderRepository
import com.latihan.latihanp2_septianramasubhan.domain.Product

class OrderRepositoryImpl : OrderRepository {
    override suspend fun getProducts(): List<Product> {
        return listOf(
            Product(id = "1", name = "Laptop", price = 8500000.0),
            Product(id = "2", name = "Mouse", price = 250000.0),
            Product(id = "3", name = "Keyboard", price = 500000.0),
            Product(id = "4", name = "Headset", price = 400000.0),
            Product(id = "5", name = "Monitor", price = 2000000.0)
        )
    }

    override suspend fun getDiscountRate(promoCode: String): Double {
        return when (promoCode.uppercase()) {
            "SEPTIAN2024" -> 0.20 // 20% discount
            "RAMA10" -> 0.10     // 10% discount
            "LATIHANP2" -> 0.25  // 25% discount
            else -> 0.0          // Invalid promo code -> 0% discount
        }
    }
}
