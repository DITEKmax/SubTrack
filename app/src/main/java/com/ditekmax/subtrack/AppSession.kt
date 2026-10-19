package com.ditekmax.subtrack

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

data class RegisteredUser(
    val name: String,
    val email: String,
    val password: String,
)

object AppSession {
    var appearance by mutableStateOf(AppearanceSettings())
    var user by mutableStateOf<RegisteredUser?>(null)
}