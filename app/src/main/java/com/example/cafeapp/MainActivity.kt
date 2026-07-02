package com.example.cafeapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.cafeapp.ui.auth.LoginActivity
import com.example.cafeapp.ui.auth.RegisterActivity

/**
 * The Main Activity is the start up page/screen of the app.
 * It acts as a welcome screen and contains the sign in and sign up buttons
 * where customers can navigate to the appropriate page to sign in or sign up.
 *
 * */
class MainActivity : AppCompatActivity() {

    /**
     * This method is called when the activity is first created.
     * It sets up customer layout/user interface and configures the edge-to-edge display.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        //This line here enables the edge-to-edge display for the main activity which allows
        // the app to draw on the entire screen.
        enableEdgeToEdge()
        //Sets the layout/user interface for the main activity from res/layout folder.
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    /**
     * This function is called when the customer clicks the sign in button.
     * It creates an intent to navigate the customer to the login activity/ Login screen.
     * */
    fun signInButton(view: View) {
        //Create an intent to open the LoginActivity
        val intent = Intent(this, LoginActivity::class.java)
        //Starts the new activity
        startActivity(intent)
    }

    /**
     * This function is called when the customer clicks the sign up button.
     * It creates an intent to navigate the customer to the register activity/ register screen.
     * */
    fun signUpButton(view: View) {
        //Create an intent to open the RegisterActivity
        val intent = Intent(this, RegisterActivity::class.java)
        //Starts the new activity
        startActivity(intent)
    }
}