package com.ditekmax.subtrack

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.serialization.Serializable

@Serializable
data class UserProfile(
    val name: String,
    val email: String,
)

data class RegisteredUser(
    val name: String,
    val email: String,
    val password: String,
) {
    fun matchesCredentials(
        email: String,
        password: String,
    ): Boolean {
        return this.email.trim().equals(
            email.trim(),
            ignoreCase = true,
        ) && this.password == password
    }
}

object AppSession {
    var appearance by mutableStateOf(AppearanceSettings())
    var user by mutableStateOf<RegisteredUser?>(null)
}