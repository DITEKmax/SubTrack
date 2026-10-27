package com.ditekmax.subtrack

import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.ditekmax.subtrack.ui.theme.SubTrackTheme
import kotlinx.serialization.Serializable

class MainActivity : LoggedActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SubTrackTheme {
                MainAppRoot(onExit = ::finish)
            }
        }
    }
}

@Serializable
enum class AppScreen(
    val logName: String,
) : NavKey {
    START("StartFragment"),
    REGISTRATION("RegistrationFragment"),
    CONTENT("ContentFragment"),
    SETTINGS("SettingsFragment"),
}

@Composable
private fun MainAppRoot(
    onExit: () -> Unit,
) {
    val backStack = rememberNavBackStack(AppScreen.START)

    var profileVersion by remember {
        mutableStateOf(0)
    }
    var errorRes by remember {
        mutableStateOf<Int?>(null)
    }

    val needsResetToStart = backStack.isEmpty() ||
            (
                    AppSession.user == null &&
                            backStack.any {
                                it == AppScreen.CONTENT || it == AppScreen.SETTINGS
                            }
                    )

    fun isCurrent(screen: AppScreen): Boolean {
        return !needsResetToStart && backStack.lastOrNull() == screen
    }

    fun goBack() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        }
    }

    fun openRegistration() {
        if (!isCurrent(AppScreen.START)) return

        errorRes = null
        backStack.add(AppScreen.REGISTRATION)
    }

    fun register(
        name: String,
        email: String,
        password: String,
    ) {
        val previousScreenIndex = backStack.lastIndex - 1
        val returnsToStart = backStack.size > 1 &&
                backStack[previousScreenIndex] == AppScreen.START

        if (!isCurrent(AppScreen.REGISTRATION) || !returnsToStart) return

        AppSession.user = RegisteredUser(
            name = name,
            email = email,
            password = password,
        )
        profileVersion++
        errorRes = null
        goBack()
    }

    fun backFromRegistration() {
        val previousScreenIndex = backStack.lastIndex - 1
        val returnsToStart = backStack.size > 1 &&
                backStack[previousScreenIndex] == AppScreen.START

        if (!isCurrent(AppScreen.REGISTRATION) || !returnsToStart) return

        goBack()
    }

    fun signIn(
        email: String,
        password: String,
    ) {
        if (!isCurrent(AppScreen.START)) return

        errorRes = null
        val user = AppSession.user

        if (user == null) {
            errorRes = R.string.account_missing
            return
        }

        val emailMatches = user.email.equals(
            other = email.trim(),
            ignoreCase = true,
        )

        if (!emailMatches || user.password != password) {
            errorRes = R.string.invalid_credentials
            return
        }

        backStack[0] = AppScreen.CONTENT
        while (backStack.size > 1) {
            goBack()
        }
    }

    fun openSettings() {
        if (!isCurrent(AppScreen.CONTENT)) return

        backStack.add(AppScreen.SETTINGS)
    }

    fun backFromSettings() {
        if (!isCurrent(AppScreen.SETTINGS)) return

        goBack()
    }

    fun finishAtRoot() {
        if (!needsResetToStart && backStack.size == 1) {
            onExit()
        }
    }

    LaunchedEffect(needsResetToStart) {
        if (needsResetToStart) {
            if (backStack.isEmpty()) {
                backStack.add(AppScreen.START)
            } else {
                while (backStack.size > 1) {
                    backStack.removeAt(backStack.lastIndex)
                }
                backStack[0] = AppScreen.START
            }
        }
    }

    BackHandler(
        enabled = !needsResetToStart && backStack.size == 1,
        onBack = ::finishAtRoot,
    )

    ScreenFrame { frameModifier ->
        if (needsResetToStart) {
            Box(modifier = frameModifier.fillMaxSize())
        } else {
            NavDisplay(
                backStack = backStack,
                modifier = frameModifier.fillMaxSize(),
                onBack = ::goBack,
                entryProvider = { key ->
                    NavEntry(key) {
                        if (key is AppScreen) {
                            ScreenLifecycleLogger(
                                screenName = key.logName,
                            )
                        }

                        when (key) {
                            AppScreen.START -> StartFragment(
                                profile = AppSession.user,
                                profileVersion = profileVersion,
                                errorRes = errorRes,
                                onEdit = {
                                    if (isCurrent(AppScreen.START)) {
                                        errorRes = null
                                    }
                                },
                                onSignIn = ::signIn,
                                onCreateAccount = ::openRegistration,
                            )

                            AppScreen.REGISTRATION -> RegistrationFragment(
                                onRegister = ::register,
                                onBackClick = ::backFromRegistration,
                            )

                            AppScreen.CONTENT -> ContentFragment(
                                onSettingsClick = ::openSettings,
                            )

                            AppScreen.SETTINGS -> {
                                val user = AppSession.user

                                SettingsFragment(
                                    userName = user?.name.orEmpty().ifBlank {
                                        stringResource(R.string.user_default)
                                    },
                                    userEmail = user?.email.orEmpty(),
                                    settings = LocalAppearanceSettings.current,
                                    onBackClick = ::backFromSettings,
                                    onThemeSelected = { selectedTheme ->
                                        AppSession.appearance =
                                            AppSession.appearance.copy(
                                                themeMode = selectedTheme,
                                            )
                                    },
                                    onAccentSelected = { selectedAccent ->
                                        AppSession.appearance =
                                            AppSession.appearance.copy(
                                                accentMode = selectedAccent,
                                            )
                                    },
                                    onTextScaleSelected = { selectedTextScale ->
                                        AppSession.appearance =
                                            AppSession.appearance.copy(
                                                textScale = selectedTextScale,
                                            )
                                    },
                                    onLanguageSelected = { selectedLanguage ->
                                        AppSession.appearance =
                                            AppSession.appearance.copy(
                                                language = selectedLanguage,
                                            )
                                    },
                                )
                            }

                            else -> error("Unsupported app screen: $key")
                        }
                    }
                },
            )
        }
    }
}