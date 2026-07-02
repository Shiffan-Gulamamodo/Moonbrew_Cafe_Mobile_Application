package com.example.cafeapp.ui.feedback

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.RatingBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.cafeapp.R
import com.example.cafeapp.ui.home.HomeActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * The feedback activity allows the logged-in user to submit feedback for the cafe items and services,
 * which include ratings and comments.
 * The feedback from the customer is stored inside the Firestore database.
 * */

class FeedbackActivity : AppCompatActivity() {

    //This is the FirebaseFirestore instance used to interact with the Firestore database and save the feedback from the customer.
    private val db = FirebaseFirestore.getInstance()
    //This gets the currently logged-in customer from the Firebase Authentication system.
    private val currentUser = FirebaseAuth.getInstance().currentUser

    //This 2 lines here declares UI elements which will be initialise in onCreate.
    private lateinit var ratingBar: RatingBar
    private lateinit var feedbackEditText: EditText

    /**
     * This method is called when the activity is first created.
     * It sets up the layout/user interface by linking the layout file and its views.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //Sets the layout/user interface for the feedback activity from res/layout folder.
        setContentView(R.layout.activity_feedback)

        // Initialises the UI elements by finding them in the activity layout.
        ratingBar = findViewById(R.id.rating_bar)
        feedbackEditText = findViewById(R.id.feedback_edit_text)
    }

    /***?
     * This function is called when the customer clicks on toolbar navigation icon in this case
     * back arrow.
     * When the customer clicks the back arrow it redirects/navigates the customer back to the
     * home page of the app and clears the activity stack.
     */
    fun onToolbarNavigationClicked(view: View) {
        val intent = Intent(this, HomeActivity::class.java)
        // These flags here ensure that pressing back arrow from the HomeActivity won't bring the customer back here.
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }

    /**
     * This function is called when the customer clicks on the submit feedback button.
     * The function here validates the customer entered input and saves the feedback from the
     * customer to the Firestore database.
     * */
    fun submitFeedbackClicked(view: View) {
        //This line here checks if the customer is logged in because feedback can only be submitted by logged in customers.
        if (currentUser == null) {
            Toast.makeText(this, "You must be logged in to submit feedback.", Toast.LENGTH_SHORT).show()
            return //This here stops the function if the customer is not logged in
        }

        //This line here gets the rating from the rating bar and the comment from the feedback edit text after removing any extra whitespace.
        val ratingValue = ratingBar.rating
        val commentValue = feedbackEditText.text.toString().trim()

        //This line here validates if the customer has provided the rating or not.
        if (ratingValue == 0.0f) {
            Toast.makeText(this, "Please provide a rating.", Toast.LENGTH_SHORT).show()
            return //This here stops the function if the customer has not provided the rating
        }

        //This here gets the current date and format it as "dd/MM/yyyy" for feedback timestamp.
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val currentDate = sdf.format(Date())

        //This section here creates a map to hold the feedback data and saves it to the Firestore database.
        //The data includes the customer ID, rating, comment, and feedback date which matches the field names in the Firestore database.
        val feedbackMap = hashMapOf(
            "CusId" to currentUser.uid,
            "Ratings" to ratingValue.toString(),
            "Comments" to commentValue,
            "FeedbackDate" to currentDate
        )

        //This section here saves the feedback data from the customer to the Firestore database.
        //The data is saved inside the "Feedback" collection in the Firestore database.
        db.collection("Feedback").add(feedbackMap)
            .addOnSuccessListener {
                //If the collected data is stored successfully is will display a toast message to the customer.
                Toast.makeText(this, "Thank you for your feedback!", Toast.LENGTH_LONG).show()
                finish()//This here finishes the FeedbackActivity and goes back to the previous activity/screen.
            }
            .addOnFailureListener { e ->
                //If the collected data is not stored successfully is will display a toast message to the customer and the error is logged.
                Log.e("FeedbackActivity", "Error submitting feedback: ", e)
                Toast.makeText(this, "Failed to submit feedback.", Toast.LENGTH_LONG).show()
            }
    }
}
