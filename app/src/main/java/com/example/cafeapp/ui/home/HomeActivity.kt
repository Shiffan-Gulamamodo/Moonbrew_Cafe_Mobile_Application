package com.example.cafeapp.ui.home

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.example.cafeapp.R
import com.example.cafeapp.data.model.CartManager
import com.example.cafeapp.data.model.Products
import com.example.cafeapp.ui.cart.CartActivity
import com.example.cafeapp.ui.feedback.FeedbackActivity
import com.example.cafeapp.ui.auth.LoginActivity
import com.example.cafeapp.ui.order.OrderActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

/**
 * The HomeActivity is the Home page for the app which displays all the item that are currently
 * available in the cafe.
 * This is basically the main screen of the app the customer is redirected here after successful login
 *
 * This activity is also responsible for fetching all products from the Firestore database,
 * grouping them by category, and displaying them to the customer in product cards.
 *
 * It also handles the bottom navigation menu and user sign-out functionality.
 * */

class HomeActivity : AppCompatActivity() {

    //These 2 lines here are used to access to get the instances of Firestore database to fetch product information from the database
    // and the current authenticated user used for managing the current user's session and signing out.
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    // ---- UI views for displaying products ----
    private lateinit var coffeeContainer: LinearLayout
    private lateinit var hotDrinksContainer: LinearLayout
    private lateinit var frappeContainer: LinearLayout
    private lateinit var dessertsContainer: LinearLayout
    // Th bottom navigation view is used by the customer for navigating between different screens of the app.
    private lateinit var bottomNav: BottomNavigationView

    /**
     * This method is called when the activity is first created.
     * It initialise the UI view, sets up layout and initiates the process of fetching and displaying products.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //Sets the layout for this activity from res/layout folder.
        setContentView(R.layout.activity_home)

        // Initialises the layout containers by finding them in the view hierarchy.
        coffeeContainer = findViewById(R.id.coffee_container)
        hotDrinksContainer = findViewById(R.id.hot_drinks_container)
        frappeContainer = findViewById(R.id.frappe_container)
        dessertsContainer = findViewById(R.id.desserts_container)
        bottomNav = findViewById(R.id.bottombar)

        // This line here sets up the click listeners for the bottom navigation menu.
        setupBottomNav()
        // This line here starts the process of fetching all products from Firestore.
        fetchAllProducts()
    }

    /**
     * This function is called when the user clicks the back arrow icon.
     * It logs the user out and redirects them to the Login screen, it is basically a sign out button.
     */
    fun signOutClicked(view: View) {
        // This line here signs the current customer out of their Firebase session.
        auth.signOut()
        val intent = Intent(this, LoginActivity::class.java)
        // This line here flags clear the activity history, so the user cannot go back to the home screen.
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }

    /**
     * This function here is called every time the activity becomes visible to the customer.
     * It ensures that only logged-in customer can access this Home screen.
     */
    override fun onResume() {
        super.onResume()
        // This line here checks if there is a currently logged-in customer.
        if (auth.currentUser == null) {
            // If there is no customer currently logged in, it immediately redirect to the Login screen.
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
            return
        }
        // This line here resets the bottom navigation bar to show the "Home" item as selected.
        bottomNav.selectedItemId = R.id.nav_Home
    }

    /**
     * This private function is kind of like the main function for Home Activity
     *  it fetches all products from the "Products" collection in Firestore.
     * And after retrieving, it groups them by category and displays them in their respective containers.
     */
    private fun fetchAllProducts() {
        // This line here fetches all the products from the "Products" collection in Firestore.
        db.collection("Products")
            .get()
            .addOnSuccessListener { documents ->
                //This section here runs after the product data is retrieved successfully
                Log.d("HomeActivity", "Successfully fetched ${documents.size()} products.")

                // This line here converts each Firestore document into a Product object, and adds the document ID,
                // and then groups the list of all products by their category name.
                val productsByCategory = documents.map { document ->
                    document.toObject(Products::class.java).apply { prodId = document.id }
                }.groupBy {
                    it.prodCategory
                }

                // This section here displays categorised products in their respective containers
                displayProductsInCategory(productsByCategory["Coffee"], coffeeContainer)
                displayProductsInCategory(productsByCategory["Hot Drinks"], hotDrinksContainer)
                displayProductsInCategory(productsByCategory["Frappe"], frappeContainer)
                displayProductsInCategory(productsByCategory["Desserts"], dessertsContainer)
            }
            .addOnFailureListener { exception ->
                // This section here is executed if there is an error fetching the products.
                Log.w("HomeActivity", "Error getting documents: ", exception)
            }
    }

    /**
     * This private function here sets up the navigation logic for the bottom navigation bar so the customer
     * can navigate between different screens of the app.
     */
    private fun setupBottomNav() {
        // This line here sets a listener that triggers when a navigation item is selected on the homepage.
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_Home -> {
                    true
                }
                // If "Cart" is selected by the customer, it start the CartActivity.
                R.id.nav_cart -> {
                    startActivity(Intent(this, CartActivity::class.java))
                    true
                }
                // If "Order" is selected by the customer, it start the OrderActivity.
                R.id.nav_order -> {
                    startActivity(Intent(this, OrderActivity::class.java))
                    true
                }
                // If "comments" is selected by the customer, it start the FeedbackActivity.
                R.id.nav_comments -> {
                    startActivity(Intent(this, FeedbackActivity::class.java))
                    true
                }
                else -> false
            }
        }
    }

    /**
     * This private function here is responsible for creating and displaying the product cards.
     * It takes a list of products and dynamically adds them as views to a specified layout container such as
     * any coffee products to the coffee category container.
     */
    private fun displayProductsInCategory(productList: List<Products>?, container: LinearLayout) {
        // This line here removes all existing views from the container to avoid duplicating items.
        container.removeAllViews()

        // If the list of products is null or empty, it will not display anything.
        if (productList.isNullOrEmpty()) {
            return
        }

        // This line here gets a LayoutInflater, which is used to create View objects from an XML layout file.
        val inflater = LayoutInflater.from(this)

        // This section here loops through each product in the provided list.
        for (product in productList) {
            // This line here creates a new item card view from the activity layout.
            val itemView = inflater.inflate(R.layout.activity_itemcards, container, false)

            // This section here finds the individual UI elements within the newly created item card.
            val productImage: ImageView = itemView.findViewById(R.id.productimage)
            val productName: TextView = itemView.findViewById(R.id.productname)
            val productPrice: TextView = itemView.findViewById(R.id.productprice)
            val addToCartButton: MaterialButton = itemView.findViewById(R.id.addtocartbtn)

            // This line here sets the product's name and price on the item card.
            productName.text = product.prodName
            productPrice.text = "£${String.format("%.2f", product.prodPrice)}"

            // The Glide library here is used to load the product image from a URL into the ImageView.
            Glide.with(this)
                .load(product.prodImage)
                .into(productImage)

            // This section here checks if the product is available and sets the add to cart button accordingly.
            if (product.prodIsAvailable) {
                //If the product is available/ true it enables the add to cart button and makes it red.
                addToCartButton.isEnabled = true
                addToCartButton.backgroundTintList = ContextCompat.getColorStateList(this, R.color.red_active)

                // This line here sets a click listener for the add to cart button.
                addToCartButton.setOnClickListener {
                    // This line here adds the selected product to the cart using the CartManager.
                    CartManager.addItem(product)
                    // This line here displays a toast message to the customer indicating that the product was added to the cart successfully.
                    Toast.makeText(this, "${product.prodName} added to cart", Toast.LENGTH_SHORT).show()
                }

            } else {
                //If the product is not available/ false it disables the add to cart button and makes it grey.
                addToCartButton.isEnabled = false
                addToCartButton.backgroundTintList = ContextCompat.getColorStateList(this, R.color.grey_inactive)
            }

            // This line here adds the completed product card view to the category container
            container.addView(itemView)
        }
    }
}
