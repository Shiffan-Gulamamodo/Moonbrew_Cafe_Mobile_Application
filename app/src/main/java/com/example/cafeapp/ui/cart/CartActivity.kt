package com.example.cafeapp.ui.cart

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.cafeapp.R
import com.example.cafeapp.data.model.ActiveOrderManager
import com.example.cafeapp.data.model.CartManager
import com.example.cafeapp.ui.order.OrderActivity
import com.google.android.gms.tasks.Tasks
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Date

/**
 * The CartActivity is responsible for managing the shopping cart in the application.
 *
 * The CartActivity displays the items the customer has selected in the cart
 * and allows the customer to add or remove items from the cart as well as increase or decrease the
 * quantity of an item in the cart.
 *
 * The pay button allows the customer to proceed to pay for the order which then creates a new order in the
 * firestore database.
 * */
class CartActivity : AppCompatActivity() {

    //This is fixed service charge of the cafe which is applied for each order and added to the total amount.
    private val fixedServiceCharge = 1.00

    // ---- UI View for displaying cart details and totals ----
    private lateinit var cartItemsContainer: LinearLayout
    private lateinit var itemsTotalText: TextView
    private lateinit var serviceChargeText: TextView
    private lateinit var grandTotalText: TextView
    private lateinit var bannerText: TextView
    private lateinit var paymentTypeDropdown: AutoCompleteTextView
    // ---- End of UI View ----

    //These 2 lines here are used to access to get the instances of Firestore database
    // and the current authenticated user.
    private val db = FirebaseFirestore.getInstance()
    private val currentUser = FirebaseAuth.getInstance().currentUser

    /**
     * This method is called when the activity is first created.
     * It initialise the UI view, sets up layout and configures the payment method type dropdown.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        // Initialises all the UI views from the layout file.
        cartItemsContainer = findViewById(R.id.cart_items_container)
        itemsTotalText = findViewById(R.id.items_total_text)
        serviceChargeText = findViewById(R.id.service_charge_text)
        grandTotalText = findViewById(R.id.total_text)
        bannerText = findViewById(R.id.itemincart_text)
        paymentTypeDropdown = findViewById(R.id.payment_type_dropdown)

        //This section here loads all the available payment method from a string array source inside values folder.
        val paymentOptions = resources.getStringArray(R.array.payment_options)
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, paymentOptions)
        paymentTypeDropdown.setAdapter(adapter)

        // This line here sets the default selection for the payment dropdown to the first option in this case its card.
        if (paymentOptions.isNotEmpty()) {
            paymentTypeDropdown.setText(paymentOptions[0], false)
        }

    }

    /**
     * This function here handles the click on the toolbar's navigation icon which is back arrow.
     * After the customer clicks the back arrow, it  will finish the activity,
     * returning the customer back to the previous screen in this case home page.
     */
    fun onToolbarNavigationClicked(view: View) {
        finish()
    }

    /**
     * This function is called when the activity is resumed.
     * It is used to refresh the cart view whenever the activity resumes (after returning from another screen)
     * to ensure it's always up-to-date.
     * */
    override fun onResume() {
        super.onResume()
        updateDynamicCartView()
    }

    /**
     * This function here dynamically updates the entire cart view, displaying all current items,
     * their quantities,prices, and recalculating subtotal, service charge, and total cost.
     * The function here rebuilds the entire cart UI from the data in the CartManager object.
     */
    private fun updateDynamicCartView() {
        // This line here clears all existing views from the container before redrawing to prevent any duplicates.
        cartItemsContainer.removeAllViews()

        // This section here gets the current list of items from the CartManager.
        val cartItems = CartManager.getCartItems()
        val inflater = LayoutInflater.from(this)
        var itemsSubtotal = 0.0

        //This line here displays the number of current items in the cart.
        bannerText.text = "You have ${cartItems.size} items in your cart"

        // This line here loops through each item in the cart and create a corresponding view for it.
        for (cartItem in cartItems) {
            // This line here adds the item's total price (price * quantity) to the subtotal.
            itemsSubtotal += cartItem.product.prodPrice * cartItem.quantity

            //Inflate layout for each cart item.
            val itemView = inflater.inflate(R.layout.activity_cartitems, cartItemsContainer, false)

            //Finds all the UI views within single item layout.
            val productName: TextView = itemView.findViewById(R.id.product_name_text)
            val productPrice: TextView = itemView.findViewById(R.id.product_price_text)
            val quantityText: TextView = itemView.findViewById(R.id.quantity_text)
            val productImage: ImageView = itemView.findViewById(R.id.product_image)
            val plusButton: MaterialButton = itemView.findViewById(R.id.plus_button)
            val minusButton: MaterialButton = itemView.findViewById(R.id.minus_button)

            // This here sets the data for the views from the cart
            productName.text = cartItem.product.prodName
            quantityText.text = cartItem.quantity.toString()
            productPrice.text = "£${String.format("%.2f", cartItem.product.prodPrice * cartItem.quantity)}"

            // This line here uses the Glide library to load the product image from a URL into the ImageView.
            Glide.with(this).load(cartItem.product.prodImage).into(productImage)

            //This small section here sets up the click listener for the plus button to increase item quantity
            plusButton.setOnClickListener {
                cartItem.quantity++
                updateDynamicCartView() // This line here redraws the cart view after updating the quantity to reflect the change.
            }

            // This section here sets up the click listener for the minus button to decrease quantity or remove the item completely from the cart.
            minusButton.setOnClickListener {
                if (cartItem.quantity > 1) {
                    cartItem.quantity--
                } else {
                    // This line here removes item completely from the cart if quantity reaches zero
                    CartManager.removeItem(cartItem)
                    Toast.makeText(this, "${cartItem.product.prodName} removed", Toast.LENGTH_SHORT).show()
                }
                updateDynamicCartView() // This line here redraws the cart view after updating the quantity to reflect the change.
            }

            // This line here adds the fully updated item view to the main container
            cartItemsContainer.addView(itemView)
        }

        // This section here calculates the final totals after processing all items.
        // Also it applies the service charge only if cart is not empty
        val serviceCharge = if (cartItems.isNotEmpty()) fixedServiceCharge else 0.0
        val grandTotal = itemsSubtotal + serviceCharge

        // This section here updates the total, service charge, and grand total text views, and formats it to two decimal places.
        itemsTotalText.text = "£${String.format("%.2f", itemsSubtotal)}"
        serviceChargeText.text = "£${String.format("%.2f", serviceCharge)}"
        grandTotalText.text = "£${String.format("%.2f", grandTotal)}"
    }

    /***
     * This function is called when the customer click on the "pay button" in the layout.
     * It handles the process of the entire order, and creation of a new order in the firestore database
     * with the item details and payment details.
     *
     */
    fun processOrderClicked(view: View) {
        // ---- Validation checks ----
        //This line here checks if the user is currently logged in.
        if (currentUser == null) {
            Toast.makeText(this, "You must be logged in to place an order.", Toast.LENGTH_SHORT).show()
            return
        }

        //This line here fetches the list of items from the CartManager.
        val cartItems = CartManager.getCartItems()
        //This line here checks if the cart is empty amd displays a message to the customer of if the cart  is empty.
        if (cartItems.isEmpty()) {
            Toast.makeText(this, "Your cart is empty.", Toast.LENGTH_SHORT).show()
            return
        }

        // Gets the chosen payment method from the dropdown menu.
        val selectedPaymentType = paymentTypeDropdown.text.toString()
        //This line here checks if the user has selected a payment type form the dropdown list or not.
        if (selectedPaymentType.isEmpty()) {
            Toast.makeText(this, "Please select a payment method.", Toast.LENGTH_SHORT).show()
            return
        }

        // ---- This section calculates the total amount and prepares the placed order data ----
        // This line here calculate the subtotal by summing up the price of each item multiplied by its quantity
        val itemsSubtotal = cartItems.sumOf { it.product.prodPrice * it.quantity }
        // This line here determines the service charge. It's the fixed amount if the cart has items, otherwise it's set to zero.
        val serviceCharge = if (cartItems.isNotEmpty()) fixedServiceCharge else 0.0
        val grandTotal = itemsSubtotal + serviceCharge

        //This section here creates a map to hold the orders data and saves it to the Firestore database.
        //The data includes the customer ID, order date, order status, and order time which matches the field names in the Firestore database.
        val newOrderMap = hashMapOf(
            "CusId" to currentUser.uid, // This is the customerId from the currently logged in user.
            "OrderDate" to Date(),
            "OrderStatus" to false,
            "OrderTime" to Date()
        )

        // This section here adds the new order to the Firestore database.
        // The data is saved inside the "Orders" collection in the Firestore database.
        db.collection("Orders").add(newOrderMap)
            .addOnSuccessListener { orderDocRef ->
                // This section here runs if the main order document was created successfully.
                // If its created successfully it gets the newly unique OrderId generated by Firestore for the new order.
                val orderId = orderDocRef.id

                // This section here creates a corresponding "OrderDetails" document in firestore database for each item in the cart.
                // This returns a list of Tasks, one for each document being created.
                val detailTasks = cartItems.map { cartItem ->
                    val newDetailMap = hashMapOf(
                        "OrderId" to orderId,
                        "ProductId" to cartItem.product.prodId, // This line save which product it is
                        "quantity" to cartItem.quantity.toLong(), // Saves the quantity of the product that were ordered
                    )

                    // This line here adds this detail record to the "OrderDetails" collection in firestore database.
                    db.collection("OrderDetails").add(newDetailMap)
                }

                //This section here creates a "Payment" record with the final amount and payment type.
                val paymentTask = run {
                    val newPaymentMap = hashMapOf(
                        "OrderId" to orderId,
                        "PaymentDate" to Date(),
                        "Amount" to grandTotal,
                        "PaymentType" to selectedPaymentType
                    )
                    // This section here adds this payment record to the "Payment" collection in firestore database.
                    db.collection("Payment").add(newPaymentMap)
                }

                //This section here waits for all the "OrderDetail" and "Payment" records to finish saving.
                Tasks.whenAll(detailTasks + paymentTask).addOnSuccessListener {
                    // This part here runs only when the main order, all order details, and the payment have been saved successfully.
                    CartManager.clearCart()// This line here clears the cart after the order is placed.
                    ActiveOrderManager.saveActiveOrderId(this, orderId) // This line here remembers this as the current active order.

                    // Displays a toast message to the customer.
                    Toast.makeText(this, "Order successful!", Toast.LENGTH_SHORT).show()

                    //This section here redirects the customer to the order activity to show their order details.
                    val intent = Intent(this, OrderActivity::class.java)
                    intent.putExtra("orderId", orderId)
                    startActivity(intent)
                    finish() // Close the cart screen so the customer can't go back to it.
                }
            }
            .addOnFailureListener { e ->
                // If anything goes wrong during the saving process, this part runs logs the error and displays a toast message to the customer.
                Log.w("CartActivity", "Error adding document", e)
                Toast.makeText(this, "Order failed. Please try again.", Toast.LENGTH_SHORT).show()
            }
    }
}
