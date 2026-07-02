package com.example.cafeapp.data.model

/***
* The OrderItem data class represents a single item within a final order
* This class links the 'Products' data class with the amount of quantity
* that was purchased by the customer as part of the order.
*
*
* @property product is the order that was ordered by the customer.
* @property quantity is the amount of quantity that was ordered by the customer/how many items were ordered.
* */
data class OrderItem(
    val product: Products = Products(),
    val quantity: Long = 0)
