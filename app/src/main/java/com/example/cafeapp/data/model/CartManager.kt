package com.example.cafeapp.data.model

/**
 * This object here manages all the items in the cart
 * It acts as a central place for the whole app to see and change the cart.
 * */
object CartManager {

    /**This is a private list which holds all the items that is currently inside the cart.
     * I have set it to private to make sure so that other parts of the app can't
     * modify the list.
     */
    private val cartItems = mutableListOf<CartItem>()

    /**
     * This function here adds items to the cart.
     * It checks if the item already exists in the cart, it increases the the quantity
     * */
    fun addItem(product: Products) {
        //This line here checks if the item already exists in the cart.
        val existingItem = cartItems.find { it.product.prodId == product.prodId }
        if (existingItem != null) {
            //This line here increases the quantity of the item by 1 if the item is already in the cart.
            existingItem.quantity++
        } else {
            //This checks if the item is not in the cart, it creates a new cart item for it and
            // adds it to the cart list with the quantity set as 1.
            cartItems.add(CartItem(product = product, quantity = 1))
        }
    }

    /**
     * This function here gets/returns all the items that is currently
     * inside the cart.
     * I have used the read-only list of cart items object here to prevent
     * other classes from modifying the cartItems list that's is being returned.
     * */
    fun getCartItems(): List<CartItem> {
        return cartItems
    }

    /**
     * This function here remove specific crat items from the cart
     * This is mostly used when the customer wants to modify the cart by removing
     * the item from the cart completely (quantity to zero).
     * */
    fun removeItem(itemToRemove: CartItem) {
        cartItems.remove(itemToRemove)
    }

    /**
     * This function here removes the cartItems list.
     * This is used when the customer clicks pay button to clear the cart and
     * take the items that the customer purchased to the order page.
     * */
    fun clearCart() {
        cartItems.clear()
    }

}
