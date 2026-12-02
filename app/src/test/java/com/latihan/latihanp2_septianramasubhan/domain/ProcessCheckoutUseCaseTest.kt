package com.latihan.latihanp2_septianramasubhan.domain

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class ProcessCheckoutUseCaseTest {

    private lateinit var repository: OrderRepository
    private lateinit var processCheckoutUseCase: ProcessCheckoutUseCase

    class FakeOrderRepository : OrderRepository {
        override suspend fun getProducts(): List<Product> {
            return listOf(
                Product("1", "Laptop", 8500000.0, 1),
                Product("2", "Mouse", 250000.0, 2)
            )
        }

        override suspend fun getDiscountRate(promoCode: String): Double {
            return when (promoCode.uppercase()) {
                "SEPTIAN2024" -> 0.20 // 20%
                "RAMA10" -> 0.10     // 10%
                else -> 0.0          // Invalid
            }
        }
    }

    @Before
    fun setUp() {
        repository = FakeOrderRepository()
        processCheckoutUseCase = ProcessCheckoutUseCase(repository)
    }

    @Test
    fun testSubtotalCalculation() = runBlocking {
        val products = listOf(
            Product("1", "Laptop", 8500000.0, 2), // 17,000,000
            Product("2", "Mouse", 250000.0, 3)     // 750,000
        )
        val result = processCheckoutUseCase(products, "")
        assertEquals(17750000.0, result.subtotal, 0.001)
    }

    @Test
    fun testDiscountCalculationWithValidPromo() = runBlocking {
        val products = listOf(
            Product("1", "Laptop", 10000000.0, 1) // Subtotal = 10,000,000
        )
        // SEPTIAN2024 gives 20% discount
        val result = processCheckoutUseCase(products, "SEPTIAN2024")
        assertEquals(10000000.0, result.subtotal, 0.001)
        assertEquals(2000000.0, result.discount, 0.001) // 20% of 10M = 2M
        assertEquals(8000000.0, result.totalPayment, 0.001)
    }

    @Test
    fun testTotalPaymentCalculation() = runBlocking {
        val products = listOf(
            Product("1", "Keyboard", 500000.0, 2) // Subtotal = 1,000,000
        )
        // RAMA10 gives 10% discount
        val result = processCheckoutUseCase(products, "RAMA10")
        assertEquals(1000000.0, result.subtotal, 0.001)
        assertEquals(100000.0, result.discount, 0.001)
        assertEquals(900000.0, result.totalPayment, 0.001)
    }

    @Test
    fun testInvalidPromoCode() = runBlocking {
        val products = listOf(
            Product("1", "Monitor", 2000000.0, 1) // Subtotal = 2,000,000
        )
        // Invalid promo code should result in 0.0 discount
        val result = processCheckoutUseCase(products, "SALAHPROMO")
        assertEquals(2000000.0, result.subtotal, 0.001)
        assertEquals(0.0, result.discount, 0.001)
        assertEquals(2000000.0, result.totalPayment, 0.001)
    }
}
