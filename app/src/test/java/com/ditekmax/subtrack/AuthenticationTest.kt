package com.ditekmax.subtrack

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthenticationTest {
    private val registeredUser = RegisteredUser(
        name = "Alice",
        email = "alice@example.com",
        password = "ExactPass123",
    )

    @Test
    fun accepts_email_with_case_and_whitespace_changes() {
        assertTrue(
            registeredUser.matchesCredentials(
                email = "  ALICE@EXAMPLE.COM ",
                password = "ExactPass123",
            ),
        )
    }

    @Test
    fun rejects_a_different_email() {
        assertFalse(
            registeredUser.matchesCredentials(
                email = "bob@example.com",
                password = "ExactPass123",
            ),
        )
    }

    @Test
    fun requires_an_exact_password() {
        assertFalse(
            registeredUser.matchesCredentials(
                email = "alice@example.com",
                password = "exactpass123",
            ),
        )
        assertFalse(
            registeredUser.matchesCredentials(
                email = "alice@example.com",
                password = "ExactPass123 ",
            ),
        )
    }
}