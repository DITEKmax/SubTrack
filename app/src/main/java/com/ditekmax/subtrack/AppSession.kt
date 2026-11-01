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
)

object AppSession {
    var appearance by mutableStateOf(AppearanceSettings())
    var user by mutableStateOf<RegisteredUser?>(null)
}