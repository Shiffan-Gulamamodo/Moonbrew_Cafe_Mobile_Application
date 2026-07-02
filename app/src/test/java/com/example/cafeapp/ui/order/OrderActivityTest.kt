package com.example.cafeapp.ui.order

import com.example.cafeapp.data.model.Order
import com.example.cafeapp.data.model.OrderItem
import com.example.cafeapp.data.model.Products
import org.junit.Assert.*
import org.junit.Test

class OrderActivityTest {
    //Helper Function for OrderActivity
    private fun calculateOrderTotal(items: List<OrderItem>): Double {
        return items.sumOf { it.product.prodPrice * it.quantity }
    }

    // Tests for order status text when OrderStatus is false
    @Test
    fun `order status text is correct for initial 'preparing' state`() {

        val order = Order(OrderStatus = false)

        val statusText = if (!order.OrderStatus) "Preparing" else "Order Ready"

        assertEquals("Status text should be 'Preparing' when OrderStatus is false", "Preparing", statusText)
    }

    // Tests for order status text when OrderStatus is true
    @Test
    fun `order status text is correct for 'ready' state`() {
        val order = Order(OrderStatus = true)

        val statusText = if (!order.OrderStatus) "Preparing" else "Order Ready"

        assertEquals("Status text should be 'Order Ready' when OrderStatus is true", "Order Ready", statusText)
    }

    // Tests for order total calculation with multiple items
    @Test
    fun `order total is calculated correctly from order details`() {

        val ChocoCookie = Products(prodId = "prod1", prodName = "Choco Cookie", prodPrice = 3.25)
        val ChaiLatte = Products(prodId = "prod2", prodName = "Chai Latte", prodPrice = 4.60)

        val items = listOf(
            OrderItem(product = ChocoCookie, quantity = 2),
            OrderItem(product = ChaiLatte, quantity = 1)
        )

        val total = calculateOrderTotal(items)

        assertEquals("Total for the order should be 11.10", 11.10, total, 0.001)
    }

    // Tests for order total calculation with a single item
    @Test
    fun `order total for a single item is correct`() {

        val product = Products(prodId = "prod1", prodName = "Cappuccino", prodPrice = 4.40)
        val items = listOf(
            OrderItem(product = product, quantity = 3)
        )

        val total = calculateOrderTotal(items)

        assertEquals("Total for a single item order should be 13.20", 13.20, total, 0.001)
    }

    // Tests for order total calculation with an empty list of items
    @Test
    fun `order total for an empty list of items is zero`() {

        val items = emptyList<OrderItem>()


        val total = calculateOrderTotal(items)

        assertEquals("Total for an empty order should be 0.0", 0.0, total, 0.001)
    }
}