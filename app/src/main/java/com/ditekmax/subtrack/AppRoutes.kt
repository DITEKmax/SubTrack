package com.ditekmax.subtrack

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface AppRoutes : NavKey {

    @Serializable
    data class Content(
        val profile: UserProfile,
    ) : AppRoutes

    @Serializable
    data class Settings(
        val profile: UserProfile,
    ) : AppRoutes
}