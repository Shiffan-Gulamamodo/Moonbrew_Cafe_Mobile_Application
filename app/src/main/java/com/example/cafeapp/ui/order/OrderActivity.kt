package com.example.cafeapp.ui.order

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.cafeapp.R
import com.example.cafeapp.data.model.ActiveOrderManager
import com.example.cafeapp.data.model.Order
import com.example.cafeapp.data.model.OrderItem
import com.example.cafeapp.data.model.Products
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * The OrderActivity is responsible ford displaying the order details of the Customers currently active order.
 * The OrderActivity fetches/retrieves data from multiple collections in the Firebase Firestore database to display
 * order item, order status and the total cost of the item.
 *
 * */

class OrderActivity : AppCompatActivity() {

    // gets an instance of the Firebase Firestore database.
    private val db = FirebaseFirestore.getInstance()

    // ---- This are all the UI view elements that display's order details ----
    private lateinit var orderIdText: TextView
    private lateinit var orderDateText: TextView
    private lateinit var orderTimeText: TextView
    private lateinit var orderStatusText: TextView
    private lateinit var orderItemsContainer: LinearLayout
    private lateinit var orderTotalText: TextView
    private lateinit var noOrderText: TextView
    private lateinit var orderDetailsScrollView: View
    // ---- End of UI Elements ----

    /**
     * The onCreate function is called when the activity is first launched.
     * It initialises the layout and checks if there’s any active order to display.
     * if there is an active order to display, it fetches and displays the order details.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order)

        // Links layout elements from xml layout file to variables.
        orderIdText = findViewById(R.id.order_id_text)
        orderDateText = findViewById(R.id.order_date_text)
        orderTimeText = findViewById(R.id.order_time_text)
        orderStatusText = findViewById(R.id.order_status_text)
        orderItemsContainer = findViewById(R.id.order_items_container)
        orderTotalText = findViewById(R.id.order_total_text)
        noOrderText = findViewById(R.id.no_order_text)
        orderDetailsScrollView = findViewById(R.id.order_details_scrollview)

        // This here sets the initial state: Hide the details and show nothing yet.
        orderDetailsScrollView.visibility = View.GONE
        noOrderText.visibility = View.GONE

        // Check for any active orderId stored locally on the device.
        val activeOrderId = ActiveOrderManager.getActiveOrderId(this)
        if (activeOrderId == null) {
            //If there are no active orders, it will display a message saying
            // "You have no active order" and hide the order details view/card.
            noOrderText.visibility = View.VISIBLE
        } else {
            // If there is an active order, it will fetch the details from the
            // firestore database and display the details view card with the order details.
            fetchAndDisplayOrderDetails(activeOrderId)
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
     * This function here Fetches the order details such as (order date, order time, order status) from Firestore database
     * using the provided orderId from the "Orders" collection in the database and displays them on the screen.
     * */
    private fun fetchAndDisplayOrderDetails(orderId: String) {
        db.collection("Orders").document(orderId).get()
            .addOnSuccessListener { orderSnapshot ->
                //This here checks if the order document exists in the database.
                if (!orderSnapshot.exists()) {
                    // If the order is not found due to it being completed or deleted, it will display a message saying
                    // "You have no active order" and hide the order details view/card.
                    noOrderText.visibility = View.VISIBLE
                    orderDetailsScrollView.visibility = View.GONE
                    // This line here clears the invalid active order ID from local storage.
                    ActiveOrderManager.clearActiveOrderId(this)
                    return@addOnSuccessListener
                }

                //This line here converts the firestore database document to an Order data class object.
                val order = orderSnapshot.toObject(Order::class.java)
                if (order != null) {
                    // This here shows the order details if there is an active order and hides the "You have no active order" message.
                    orderDetailsScrollView.visibility = View.VISIBLE
                    noOrderText.visibility = View.GONE

                    //populates the UI elements with the order details meaning displays the orderId.
                    orderIdText.text = "Order ID: #${orderSnapshot.id}"

                    //This section here formats the order date and time and displays it on the screen.
                    val sdfDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                    val sdfTime = SimpleDateFormat("hh:mm a", Locale.getDefault())
                    val orderDate = order.OrderDate
                        ?: Date() // This line here handles the case where the order date is null.
                    orderDateText.text = "Date: ${sdfDate.format(orderDate)}"
                    orderTimeText.text = "Time: ${sdfTime.format(orderDate)}"

                    //This line here updates the order status and displays it on the screen such as "Preparing" or "Order Ready".
                    updateStatus(order.OrderStatus, orderId)

                    // This 2 lines here retrieves/fetches the individual items and payment details associated with this order.
                    fetchOrderItems(orderId)
                    fetchPayment(orderId)
                }
            }.addOnFailureListener {
                // This here handle the case where the fetch fails
                noOrderText.visibility = View.VISIBLE
                orderDetailsScrollView.visibility = View.GONE
            }
    }

    /**
     * This private function here updates the order status and displays it on the screen.
     * If the order is still being prepared, it will simulates the preparation time and then
     * change the status to "Order Ready" after 10 seconds, updating the Firestore database document.
     * */
    private fun updateStatus(initialStatus: Boolean, orderId: String) {
        if (!initialStatus) { // If the order status is false it means the order is still being prepared.
            //This 2 line here shows the test that will be displayed and the background when the order is being prepared.
            orderStatusText.text = "Preparing"
            orderStatusText.background = ContextCompat.getDrawable(this, R.drawable.status_background_preparing)

            //This section here simulates the preparation time (10 seconds) before marking as ready.
            Handler(Looper.getMainLooper()).postDelayed({
                // After the delay of 10 seconds, it will update the status UI to "Order Ready" and change the background as well.
                orderStatusText.text = "Order Ready"
                orderStatusText.background = ContextCompat.getDrawable(this, R.drawable.status_background_ready)

                //This line here will update the order status in the Firestore database document to 'true' after the order is ready.
                db.collection("Orders").document(orderId).update("OrderStatus", true)

                //This line here will show a toast message to the customer and notify the customer that their order is ready.
                Toast.makeText(this, "Your order is now ready for collection!", Toast.LENGTH_LONG).show()

            }, 10000) //This is the 10 second delay before the order is marked as ready.
        } else {// If the order status is already 'true' (the order is ready).
            // It will display the "Order Ready" status on the screen and change the background.
            orderStatusText.text = "Order Ready"
            orderStatusText.background = ContextCompat.getDrawable(this, R.drawable.status_background_ready)

            // This line here clears the active order ID from local storage after the order is ready.
            ActiveOrderManager.clearActiveOrderId(this)
        }
    }

    /**
     * This function here retrieves/fetches  all items belonging to a given order from the "OrderDetails" collection in the database.
     * It then reads from "OrderDetails" and then retrieves corresponding product item and its details from "Products" collection in the database.
     */
    private fun fetchOrderItems(orderId: String) {
        db.collection("OrderDetails").whereEqualTo("OrderId", orderId).get()
            .addOnSuccessListener { detailsSnapshot ->
                val productTasks = mutableListOf<Task<DocumentSnapshot>>()
                val quantities = mutableMapOf<String, Long>()

                // For each item in the order details, it creates a task to retrieve its full product details.
                for (document in detailsSnapshot.documents) {
                    val productId = document.getString("ProductId")
                    val quantity = document.getLong("quantity")
                    if (productId != null && quantity != null) {
                        // This line here creates a task to get the product document from the "Products" collection in the database.
                        productTasks.add(db.collection("Products").document(productId).get())
                        // This line here stores the quantity associated with this productId.
                        quantities[productId] = quantity
                    }
                }

                // The use tasks.whenAllSuccess function here waits for all product data to load, then displays them in the UI.
                Tasks.whenAllSuccess<DocumentSnapshot>(productTasks).addOnSuccessListener { productDocs ->
                    val items = productDocs.mapNotNull { doc ->
                        // Once all product documents are retrieved, it will map them to a list of OrderItem objects.
                        val product = doc.toObject(Products::class.java)
                        if (product != null) {
                            // This line here combines the product data with its quantity for this order.
                            OrderItem(product, quantities[doc.id] ?: 0)
                        } else {
                            null
                        }
                    }
                    //This line gere displays the final list of items in the UI.
                    displayItems(items)
                }
            }
    }

    /**
     * This function here dynamically creates and adds views for each order item to the UI's LinearLayout.
     */
    private fun displayItems(items: List<OrderItem>) {
        orderItemsContainer.removeAllViews() // This line here clears any existing item views in the container.
        val inflater = LayoutInflater.from(this)
        // This section here creates a new view for each order item.
        for (item in items) {
            val itemView = inflater.inflate(R.layout.activity_orderitem_details, orderItemsContainer, false)
            val itemName: TextView = itemView.findViewById(R.id.item_name)
            val itemQuantity: TextView = itemView.findViewById(R.id.item_quantity)

            // This here sets  product name and quantity in the item view.
            itemName.text = item.product.prodName
            itemQuantity.text = "x${item.quantity}"

            // This line here adds the newly created item view to the container.
            orderItemsContainer.addView(itemView)
        }
    }

    /**
     * This function here retrieves the total payment amount for the order from the "Payment"
     * collection in Firestore database and displays it on the screen.
     */
    private fun fetchPayment(orderId: String) {
        db.collection("Payment").whereEqualTo("OrderId", orderId).get()
            .addOnSuccessListener { paymentSnapshot ->
                // This line here checks if a payment record was found for this order.
                if (paymentSnapshot.documents.isNotEmpty()) {
                    // If a payment record is found, it will display the total payment amount.
                    val total = paymentSnapshot.documents[0].getDouble("Amount") ?: 0.0
                    // This line here formats and displays the total amount with a currency symbol of pound.
                    orderTotalText.text = String.format("£%.2f", total)
                }
            }
    }
}
