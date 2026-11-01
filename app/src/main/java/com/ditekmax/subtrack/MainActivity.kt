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
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.ditekmax.subtrack.ui.theme.SubTrackTheme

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

@Composable
private fun MainAppRoot(
    onExit: () -> Unit,
) {
    val backStack = rememberNavBackStack(AppRoutes.Start())

    var profileVersion by remember {
        mutableStateOf(0)
    }
    var errorRes by remember {
        mutableStateOf<Int?>(null)
    }

    val hasProfileOrProtectedRoute = backStack.any { route ->
        when (route) {
            is AppRoutes.Start -> route.profile != null
            is AppRoutes.Content, is AppRoutes.Settings -> true
            else -> false
        }
    }

    val needsResetToStart = backStack.isEmpty() ||
            (
                    AppSession.user == null &&
                            hasProfileOrProtectedRoute
                    )

    fun isCurrent(
        route: AppRoutes,
    ): Boolean {
        return !needsResetToStart &&
                backStack.lastOrNull() == route
    }

    fun goBack() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        }
    }

    fun openRegistration(
        startRoute: AppRoutes.Start,
    ) {
        if (!isCurrent(startRoute)) return

        errorRes = null
        backStack.add(AppRoutes.Registration)
    }

    fun register(
        registrationRoute: AppRoutes.Registration,
        name: String,
        email: String,
        password: String,
    ) {
        val registrationIndex = backStack.lastIndex
        val startIndex = registrationIndex - 1

        if (
            !isCurrent(registrationRoute) ||
            startIndex < 0 ||
            backStack[startIndex] !is AppRoutes.Start
        ) {
            return
        }

        val profile = UserProfile(
            name = name,
            email = email,
        )

        AppSession.user = RegisteredUser(
            name = name,
            email = email,
            password = password,
        )

        backStack[startIndex] = AppRoutes.Start(
            profile = profile,
        )
        profileVersion++
        errorRes = null

        backStack.removeAt(registrationIndex)
    }

    fun backFromRegistration(
        registrationRoute: AppRoutes.Registration,
    ) {
        val startIndex = backStack.lastIndex - 1

        if (
            !isCurrent(registrationRoute) ||
            startIndex < 0 ||
            backStack[startIndex] !is AppRoutes.Start
        ) {
            return
        }

        goBack()
    }

    fun signIn(
        startRoute: AppRoutes.Start,
        email: String,
        password: String,
    ) {
        if (!isCurrent(startRoute)) return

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

        backStack[0] = AppRoutes.Content(
            profile = UserProfile(
                name = user.name,
                email = user.email,
            ),
        )

        while (backStack.size > 1) {
            goBack()
        }
    }

    fun openSettings(
        contentRoute: AppRoutes.Content,
    ) {
        if (!isCurrent(contentRoute)) return

        backStack.add(
            AppRoutes.Settings(
                profile = contentRoute.profile,
            ),
        )
    }

    fun backFromSettings(
        settingsRoute: AppRoutes.Settings,
    ) {
        val contentIndex = backStack.lastIndex - 1

        if (
            !isCurrent(settingsRoute) ||
            contentIndex < 0 ||
            backStack[contentIndex] !is AppRoutes.Content
        ) {
            return
        }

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
                backStack.add(AppRoutes.Start())
            } else {
                while (backStack.size > 1) {
                    backStack.removeAt(backStack.lastIndex)
                }

                backStack[0] = AppRoutes.Start()
            }
        }
    }

    BackHandler(
        enabled = !needsResetToStart && backStack.size == 1,
        onBack = ::finishAtRoot,
    )

    ScreenFrame { frameModifier ->
        if (needsResetToStart) {
            Box(
                modifier = frameModifier.fillMaxSize(),
            )
        } else {
            NavDisplay(
                backStack = backStack,
                modifier = frameModifier.fillMaxSize(),
                onBack = ::goBack,
                entryProvider = entryProvider {
                    entry<AppRoutes.Start> { route ->
                        ScreenLifecycleLogger(
                            screenName = "StartFragment",
                        )

                        StartFragment(
                            profile = route.profile,
                            profileVersion = profileVersion,
                            errorRes = errorRes,
                            onEdit = {
                                if (isCurrent(route)) {
                                    errorRes = null
                                }
                            },
                            onSignIn = { email, password ->
                                signIn(
                                    startRoute = route,
                                    email = email,
                                    password = password,
                                )
                            },
                            onCreateAccount = {
                                openRegistration(route)
                            },
                        )
                    }

                    entry<AppRoutes.Registration> { route ->
                        ScreenLifecycleLogger(
                            screenName = "RegistrationFragment",
                        )

                        RegistrationFragment(
                            onRegister = { name, email, password ->
                                register(
                                    registrationRoute = route,
                                    name = name,
                                    email = email,
                                    password = password,
                                )
                            },
                            onBackClick = {
                                backFromRegistration(route)
                            },
                        )
                    }

                    entry<AppRoutes.Content> { route ->
                        ScreenLifecycleLogger(
                            screenName = "ContentFragment",
                        )

                        ContentFragment(
                            onSettingsClick = {
                                openSettings(route)
                            },
                        )
                    }

                    entry<AppRoutes.Settings> { route ->
                        ScreenLifecycleLogger(
                            screenName = "SettingsFragment",
                        )

                        SettingsFragment(
                            userName = route.profile.name.ifBlank {
                                stringResource(R.string.user_default)
                            },
                            userEmail = route.profile.email,
                            settings = LocalAppearanceSettings.current,
                            onBackClick = {
                                backFromSettings(route)
                            },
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
                },
            )
        }
    }
}