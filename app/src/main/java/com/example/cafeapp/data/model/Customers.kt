package com.example.cafeapp.data.model
/**
 * This is a data class that holds information about a single customer
 * This class is used to model customer data retrieved from or sent to Firestore Database.
 * It holds all the necessary information related to a customers.
 *
 * */
data class Customers(
    //This a Customer unique id in sql term a primary key that is auto generated from firebase.
    var cusId: String = "",
    //This is Customer full name
    var cusFullName: String = "",
    //This is Customer Email
    var cusEmail: String = "",
    //This is Customer Phone Number
    var cusPhoneNo : String = "",
    //This is Customer Username
    var cusUserName : String = "",
    //This is Customer Password
    var cusPassword : String = "",
    //This checks if the customer is active or not,
    //it is default set to 'true' which means active and 'false' means inactive.
    var cusIsActive : Boolean = true
)


