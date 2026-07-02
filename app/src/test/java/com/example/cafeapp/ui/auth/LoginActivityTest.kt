package com.example.cafeapp.ui.auth

import org.junit.Assert.*
import org.junit.Test

class LoginActivityTest {

    // Helper function to validate login input
    private fun validateLoginInput(email: String, password: String): Boolean {
        if (email.isEmpty() || password.isEmpty()) {
            return false
        }
        return true
    }

    @Test
    // This test case here checks for an empty email field
    fun `validateLoginInput with empty email returns false`() {
        val result = validateLoginInput(
            email = "", // Empty email
            password = "password123"
        )
        assertFalse("Login should fail with an empty email", result)
    }

    @Test
    // This test case here checks for an empty password field
    fun `validateLoginInput with empty password returns false`() {
        val result = validateLoginInput(
            email = "AB@example.com",
            password = "" // Empty password
        )
        assertFalse("Login should fail with an empty password", result)
    }

    @Test
    // This test case here checks for empty fields in both email and password fields
    fun `validateLoginInput with all empty fields returns false`() {
        val result = validateLoginInput(
            email = "", // Empty email
            password = "" // Empty password
        )
        assertFalse("Login should fail when all fields are empty", result)
    }

    @Test
    // Test case for valid inputs
    fun `validateLoginInput with valid inputs returns true`() {
        val result = validateLoginInput(
            email = "AB@example.com",
            password = "password123"
        )
        assertTrue("Login should succeed with valid inputs", result)
    }
}
