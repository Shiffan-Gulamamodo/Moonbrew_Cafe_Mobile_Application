package com.example.cafeapp.ui.auth

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.cafeapp.MainActivity
import com.example.cafeapp.R
import com.example.cafeapp.data.model.Customers
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

/**
 * The Register Activity here handles the Customer Registration process.
 * This activity collects the Customer information such as email, phone no and creates a new account
 * for the customer using firebase authentication.
 *
 * The information collected from the customer is stored inside the Firestore Database.
 */
class RegisterActivity : AppCompatActivity() {

    //Firebase Authentication instance which is used for managing customer registration and login.
    private lateinit var auth: FirebaseAuth
    //Firestore Database instance which is used to store collected customer information.
    private lateinit var db: FirebaseFirestore

    /**
     * This method is called when the activity is first created.
     * It sets up the customer layout/User interface and initialises the Firebase Authentication and Firestore instances.
     */
    override fun onCreate(savedInstanceState: Bundle?) {

        //Sets the layout for the activity from res/layout folder.
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        //This initialises the Firebase Authentication instance and Firestore Database instance.
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()
    }

    /**
     * This method is called when the user clicks the "Register button".
     * This method here validates the customer input and proceeds with the registration process.
     */
    fun submitRegisterClicked(view: View) {
        //This  5 lines here gets the customer input from the text fields and removes any whitespaces before and after the text
        val fullName = findViewById<TextInputEditText>(R.id.fullname_edit_text).text.toString().trim()
        val username = findViewById<TextInputEditText>(R.id.username_edit_text).text.toString().trim()
        val email = findViewById<TextInputEditText>(R.id.emailaddress_edit_text).text.toString().trim()
        val phone = findViewById<TextInputEditText>(R.id.phoneNo_edit_text).text.toString().trim()
        val password = findViewById<TextInputEditText>(R.id.customerpassword_edit_text).text.toString().trim()

        // ---- This is the Input Validation  section ----
        //This line here checks if any required fields are empty
        if (fullName.isEmpty() || username.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            return
        }
        //This line here checks if the entered phone number is of correct length
        if (phone.length != 10 && phone.length != 11) {
            Toast.makeText(this, "Phone number must be 10 or 11 digits long", Toast.LENGTH_SHORT).show()
            return
        }
        //This line here checks if the entered password is at least 8 characters long and meets the minimum length requirement
        if (password.length < 8) {
            Toast.makeText(this, "Password must be at least characters long", Toast.LENGTH_SHORT).show()
            return
        }
        // Validation passed, proceed with registration

        //This line here creates a new customer  account with Firebase Authentication using their provided email and password using
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                //If the account is created successfuly
                if (task.isSuccessful) {
                    // If the account is created successfully, it retrieve the newly created Firebase customer and their unique CustomerID
                    val firebaseUser = auth.currentUser
                    val userId = firebaseUser?.uid

                    // if a valid Customer ID was returned,  it save the customer details in Firestore database.
                    if (userId != null) {
                        saveUserDetails(userId, fullName, username, email, phone, password)
                    } else {
                        //This line here handles the case where the Customer ID is Null
                        Toast.makeText(this, "Failed to get user ID.", Toast.LENGTH_SHORT).show()
                    }

                } else {
                    //If the Customer account creation fails it logs the error and displays a toast message to the customer
                    Log.w("RegisterActivity", "createUserWithEmail:failure", task.exception)
                    Toast.makeText(
                        baseContext, "Registration failed: ${task.exception?.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    /**
     * This method is called when the customer clicks the "Cancel Button".
     * When the Button is clicked it takes the customer back to the Main activity.
     * */
    fun cancelRegisterClicked(view: View) {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
    }

    /**
     * This private method is responsible for saving the customer details to the Firestore database.
     * The details are stored in the Customers collection in firestore
     * */
    private fun saveUserDetails(cusId: String, cusFullName: String, cusUserName: String, cusEmail: String, cusPhoneNo: String, cusPassword: String) {
        //Creating a new Customer object with all the provided Customer details
        val newUser = Customers(
            cusId = cusId,
            cusFullName = cusFullName,
            cusUserName = cusUserName,
            cusEmail = cusEmail,
            cusPhoneNo = cusPhoneNo,
            cusIsActive = true, //By default the new customer is active
            cusPassword = cusPassword // Storing the password for just testng purpose
        )

        // Saving the new Customer object to the firestore database in "Customers" collection with their unique Customer ID as the document ID"
        db.collection("Customers").document(cusId)
            .set(newUser)
            .addOnSuccessListener {
                //If the registration/saving the collected data to the database is successful it displays a toast message to the customer.
                Log.d("RegisterActivity", "DocumentSnapshot successfully written!")
                Toast.makeText(this, "Registration was Successful! Please log in.", Toast.LENGTH_LONG).show()

                //After successful registration this line here redirects the customer to the Login Activity to Log in  with their new account
                val intent = Intent(this, LoginActivity::class.java)
                // Clear the back stack so the user can't go back to the register page.
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                //Closes the registration activity
                finish()
            }
            .addOnFailureListener { e ->
                //If the registration/saving the collected data to the database fails it logs the error and displays a toast message to the customer.
                Log.w("RegisterActivity", "Error writing document", e)
                Toast.makeText(this, "Error saving user details: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

}
