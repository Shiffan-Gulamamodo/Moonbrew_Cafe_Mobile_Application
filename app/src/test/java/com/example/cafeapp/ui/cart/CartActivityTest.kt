package com.example.cafeapp.ui.cart

import com.example.cafeapp.data.model.CartItem
import com.example.cafeapp.data.model.Products
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class CartActivityTest {

    // Helper Functions for CartActivity
    private lateinit var localCart: MutableList<CartItem>

    @Before
    fun setup() {
        localCart = mutableListOf()
    }

    private fun calculateSubtotal(): Double {
        return localCart.sumOf { it.product.prodPrice* it.quantity }
    }

    private fun incrementItemQuantity(productId: String) {
        val item = localCart.find { it.product.prodId == productId }
        item?.let {
            it.quantity++
        }
    }

    private fun decrementOrRemoveItem(productId: String) {
        val item = localCart.find { it.product.prodId == productId }
        item?.let {
            if (it.quantity > 1) {
                it.quantity--
            } else {
                localCart.remove(it)
            }
        }
    }

    private fun addItemToCart(product: Products, quantity: Int) {
        localCart.add(CartItem(product, quantity))
    }

    // Tests for subtotal calculation with a single item in the cart
    @Test
    fun `subtotal calculation for single item is correct`() {

        val product = Products(prodId = "prod1", prodName = "Cappuccino", prodPrice = 4.40)
        addItemToCart(product, 2)

        val subtotal = calculateSubtotal()

        assertEquals("Subtotal should be 8.80 for two Cappuccino", 8.80, subtotal, 0.001)
    }

    // Tests for subtotal calculation with multiple items
    @Test
    fun `subtotal calculation for multiple items is correct`() {

        val Cappuccino = Products(prodId = "prod1", prodName = "Cappuccino", prodPrice = 4.40)
        val ChaiLatte = Products(prodId = "prod2", prodName = "Chai Latte", prodPrice = 4.60)
        addItemToCart(Cappuccino, 1)
        addItemToCart(ChaiLatte, 3)

        val subtotal = calculateSubtotal()

        assertEquals("Subtotal for multiple items should be 18.20", 18.20, subtotal, 0.001)
    }

    // Tests for incrementing item quantity by one
    @Test
    fun `incrementing quantity increases item quantity by one`() {

        val product = Products(prodId = "prod1", prodName = "Cappuccino", prodPrice = 4.40)
        addItemToCart(product, 1)

        incrementItemQuantity("prod1")

        val updatedItem = localCart.find { it.product.prodId == "prod1" }
        assertEquals("Item quantity should be 2 after incrementing", 2, updatedItem?.quantity)
    }

    // Tests for decrementing item quantity by one
    @Test
    fun `decrementing quantity decreases item quantity by one`() {
        val product = Products(prodId = "prod1", prodName = "Cappuccino", prodPrice = 4.40)
        addItemToCart(product, 3)

        decrementOrRemoveItem("prod1")

        // Assert
        val updatedItem = localCart.find { it.product.prodId == "prod1" }
        assertEquals("Item quantity should be 2 after decrementing", 2, updatedItem?.quantity)
    }

    // Tests for removing an item from the cart when quantity is 1
    @Test
    fun `decrementing item with quantity 1 removes it from cart`() {

        val Cappuccino = Products(prodId = "prod1", prodName = "Cappuccino", prodPrice = 4.40)
        val ChaiLatte = Products(prodId = "prod2", prodName = "Chai Latte", prodPrice = 4.60)

        addItemToCart(Cappuccino, 1)
        addItemToCart(ChaiLatte, 2)
        assertEquals("Cart should have 2 items before removal", 2, localCart.size)

        decrementOrRemoveItem("prod1")

        assertEquals("Cart should have 1 item after removal", 1, localCart.size)
        assertNull("Cappuccino should be removed from the cart", localCart.find { it.product.prodId == "prod1" })
    }

    // Tests for calculating subtotal of an empty cart
    @Test
    fun `subtotal for empty cart is zero`() {

        val subtotal = calculateSubtotal()

        assertEquals("Subtotal of an empty cart should be 0.0", 0.0, subtotal, 0.001)
    }
}