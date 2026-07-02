package com.example.cafeapp.ui.auth

import org.junit.Assert.*
import org.junit.Test
import java.util.regex.Pattern

class RegisterActivityTest {

    //Helper Function to validate registration input
    private fun validateRegistrationInput(
        fullName: String,
        username: String,
        email: String,
        phone: String,
        password: String
    ): Boolean {
        // Helper function to recreate the email validation
        val emailRegex = Pattern.compile(
            "[a-zA-Z0-9\\+\\.\\_\\%\\-\\+]{1,256}" +
                    "\\@" +
                    "[a-zA-Z0-9][a-zA-Z0-9\\-]{0,64}" +
                    "(" +
                    "\\." +
                    "[a-zA-Z0-9][a-zA-Z0-9\\-]{0,25}" +
                    ")+"
        )

        // Checks for empty fields
        if (fullName.isEmpty() || username.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty()) {
            return false
        }
        // Checks for minimum length of password
        if (password.length < 8) {
            return false
        }
        // Checks for valid email
        if (!emailRegex.matcher(email).matches()) {
            return false
        }
        return true
    }

    @Test
    //Checks for poor email address
    fun `submitRegistrationDetailsClicked with bad email returns false`() {
        val result = validateRegistrationInput(
            fullName = "Ab Deviliers",
            username = "ABD",
            email = "AB_email",
            phone = "09876543210",
            password = "helloworldp"
        )
        assertFalse("Registration should fail due to a poorly formatted email address", result)
    }

    @Test
    // Checks for empty Full name
    fun `submitRegistrationDetailsClicked with empty name returns false`() {
        val result = validateRegistrationInput(
            fullName = "",
            username = "ABD",
            email = "AB@example.com",
            phone = "09876543210",
            password = "password"
        )
        assertFalse("Registration should fail due to an empty name", result)
    }

    @Test
    // Checks if the password meets the minimum length requirement of 8 characters
    fun `submitRegistrationDetailsClicked with short password returns false`() {
        val result = validateRegistrationInput(
            fullName = "Ab Deviliers",
            username = "ABD",
            email = "AB_email",
            phone = "09876543210",
            password = "abd"
        )
        assertFalse("Registration should fail due to a short password", result)
    }

    @Test
    // Checks that all fields are filled
    fun `submitRegistrationDetailsClicked with valid inputs returns true`() {
        val result = validateRegistrationInput(
            fullName = "Ab Deviliers",
            username = "ABD",
            email = "AB@gmail.com",
            phone = "09876543210",
            password = "password123"
        )
        assertTrue("Registration should succeed with valid inputs", result)
    }
}
