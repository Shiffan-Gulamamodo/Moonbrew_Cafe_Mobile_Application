package com.example.cafeapp.data.model

import com.google.firebase.firestore.PropertyName

/**
 * This data class here is use to hold information about a single product stored in the firebase
 * firestore database
 *
 *
 * The @PropertyName is used to map the kotlin properties to match the fields in the firestore database.
 *
 * @property prodId is the unique id (in SQL term primary key) of the Product collection.
 * @property prodName is the name of the item.
 * @property prodPrice is the price of the item.
 * @property prodImage is the url of the image of the item that's stored in the database.
 * @property prodIsAvailable check if the item is available or not in the stock.
 * @property prodCategory is the category of the item such as "Hot Drinks", "Coffee".
 * */
data class Products(
    var prodId: String = "",

    // This line maps the Kotlin property 'prodName' to the Firestore field "ProdName".
    // '@get' and '@set' specify that both the getter and setter should use the Firestore property name.
    @get:PropertyName("ProdName") @set:PropertyName("ProdName")
    var prodName: String = "",

    // This line maps the Kotlin property 'prodPrice' to the Firestore field "ProdPrice".
    @get:PropertyName("ProdPrice") @set:PropertyName("ProdPrice")
    var prodPrice: Double = 0.0,

    // This line maps 'prodImage' to "ProdImage" in Firestore.
    @get:PropertyName("ProdImage") @set:PropertyName("ProdImage")
    var prodImage: String = "",

    // This line maps 'prodIsAvailable' to "prodIsAvailable" in Firestore.
    @get:PropertyName("ProdIsAvailable") @set:PropertyName("ProdIsAvailable")
    var prodIsAvailable: Boolean = true,

    // This line maps 'prodCategory' to "ProdCategory" in Firestore.
    @get:PropertyName("ProdCategory") @set:PropertyName("ProdCategory")
    var prodCategory: String = ""

)
