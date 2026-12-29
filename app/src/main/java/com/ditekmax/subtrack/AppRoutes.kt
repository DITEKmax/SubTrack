package com.ditekmax.subtrack

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface AppRoutes : NavKey {

    @Serializable
    data class Start(
        val profile: UserProfile? = null,
        val profileVersion: Int = 0,
    ) : AppRoutes

    @Serializable
    data object Registration : AppRoutes

    @Serializable
    data class Content(
        val profile: UserProfile,
    ) : AppRoutes

    @Serializable
    data class Settings(
        val profile: UserProfile,
    ) : AppRoutes
}