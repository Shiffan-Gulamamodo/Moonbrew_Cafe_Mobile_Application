package com.example.cafeapp.data.model

/***
 * The CartItem data class represents a single item within the cart
 * The CartItem data class groups 'Products' data class with the amount of quantity
 * of the item the customer want to purchase.
 *
 * @property product holds every single information about the item.
 * @property quantity holds the amount of item the customer want to purchase.
 * */

data class CartItem(val product: Products,
                    var quantity: Int = 1)
