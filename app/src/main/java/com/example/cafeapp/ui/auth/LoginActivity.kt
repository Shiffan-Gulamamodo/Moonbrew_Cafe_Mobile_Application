package com.example.cafeapp.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.cafeapp.MainActivity
import com.example.cafeapp.R
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth

/**
 * The Login Activity here handles the user login process which uses Firebase Authentication. to sign in user with
 * their registered email and password.
 * */

class LoginActivity : AppCompatActivity() {

    //This is the Firebase Authentication instance which handles the login/authentication process.
    private lateinit var auth: FirebaseAuth

    /**
     * The onCreate method is called when the activity is first created.
     * This method sets up the layout/User Interface and initialises the Firebase Authentication instance.
     * */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //This sets the layout for the activity which is stored inside the res/layout folder.
        setContentView(R.layout.activity_login)

        //This initialises the Firebase Authentication instance.
        auth = FirebaseAuth.getInstance()
    }

    /**
     * This method is called when the user clicks "Submit Button" in the layout.
     * When the submit button is clicked it reads the entered customer's email and password,
     * validates them and then attempts to sign in the Customer using Firebase Authentication.
     * */
    fun submitButtonClicked(view: View) {
        //This gets the email and password input fields from the activity_login.xml layout.
        val emailEditText = findViewById<TextInputEditText>(R.id.email_edit_text)
        val passwordEditText = findViewById<TextInputEditText>(R.id.password_edit_text)

        //This line here gets the text(Customer Input) from the input field
        //and removes any whitespaces before and after the text.
        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString().trim()

        //This here is a validation which checks if the email or password field is empty.
        if (email.isEmpty() || password.isEmpty()) {
            //If either the password or email field is empty it shows a toast message which asks the customer to fill all the field.
            Toast.makeText(this, "Please enter both Email and Password", Toast.LENGTH_SHORT).show()
            return
        }

        // This line here uses firebase authentication to sign in the customer with their email and password.
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                //When the login process is complete it checks if the task was successful.
                if (task.isSuccessful) {
                    //If the login is successful it will show a toast message to the customer and navigate the customer to the main app/ Home Activity.
                    Toast.makeText(this, "Login Successful!", Toast.LENGTH_SHORT).show()
                    //Takes the user to the main part of the app which is the Home Activity/ Menu page.
                    navigateToMainApp()
                } else {
                    //If the login fails it will show a toast message to the customer with the error message.
                    Toast.makeText(this, "Login Failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }

    /**
     * This method is called when the customer clicks the "Cancel Button".
     * When the Button is clicked it takes the customer back to the Main activity.
     * */
    fun cancelButtonClicked(view: View) {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
    }

    /**
     * This private function is responsible for navigating the customer to the main app/ Home Activity
     * after the customer's successful login.
     *
     * It also clears the current activity stack to prevent the user from going back to the login screen
     * when pressing the back button.
     * */
    private fun navigateToMainApp() {
        val intent = Intent(this, com.example.cafeapp.ui.home.HomeActivity::class.java)
        // These flags tell Android to start a new task and clear the old ones
        // which prevents the user from going back to the LoginActivity.
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        //Starts the new activity using the created intent.
        startActivity(intent)
        //This line here closes the Login Activity so it's removed from the memory.
        finish()
    }
}
