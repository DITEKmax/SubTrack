package com.ditekmax.subtrack

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay

@Composable
fun AppNavigation(
    onExit: () -> Unit,
    onThemeSelected: (ThemeMode) -> Unit,
    onAccentSelected: (AccentMode) -> Unit,
    onTextScaleSelected: (TextScale) -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit,
    contentScreen: @Composable (() -> Unit) -> Unit = { onSettingsClick ->
        ContentFragment(onSettingsClick = onSettingsClick)
    },
    backupContent: @Composable () -> Unit = { SubscriptionFileDetails() },
) {
    val backStack = rememberNavBackStack(
        AppRoutes.Start(),
    )

    fun navigateBack() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        } else {
            onExit()
        }
    }

    BackHandler(
        enabled = backStack.size == 1,
        onBack = onExit,
    )

    ScreenFrame { frameModifier ->
        NavDisplay(
            backStack = backStack,
            modifier = frameModifier.fillMaxSize(),
            onBack = ::navigateBack,
            entryProvider = entryProvider {
                entry<AppRoutes.Start> { route ->
                    ScreenLifecycleLogger(
                        screenName = "StartFragment",
                    )

                    val loginErrorRes = remember {
                        mutableStateOf<Int?>(null)
                    }

                    StartFragment(
                        profile = route.profile,
                        profileVersion = route.profileVersion,
                        errorRes = loginErrorRes.value,
                        onEdit = {
                            if (backStack.lastOrNull() == route) {
                                loginErrorRes.value = null
                            }
                        },
                        onSignIn = { email, password ->
                            if (backStack.lastOrNull() == route) {
                                val user = AppSession.user

                                when {
                                    user == null -> {
                                        loginErrorRes.value =
                                            R.string.account_missing
                                    }

                                    !user.matchesCredentials(
                                        email = email,
                                        password = password,
                                    ) -> {
                                        loginErrorRes.value =
                                            R.string.invalid_credentials
                                    }

                                    else -> {
                                        loginErrorRes.value = null

                                        val profile = UserProfile(
                                            name = user.name,
                                            email = user.email,
                                        )

                                        backStack.clear()
                                        backStack.add(
                                            AppRoutes.Content(
                                                profile = profile,
                                            ),
                                        )
                                    }
                                }
                            }
                        },
                        onCreateAccount = {
                            if (backStack.lastOrNull() == route) {
                                loginErrorRes.value = null
                                backStack.add(AppRoutes.Registration)
                            }
                        },
                    )
                }

                entry<AppRoutes.Registration> { route ->
                    ScreenLifecycleLogger(
                        screenName = "RegistrationFragment",
                    )

                    RegistrationFragment(
                        onRegister = { name, email, password ->
                            if (backStack.lastOrNull() == route) {
                                val startIndex = backStack.indexOfLast {
                                    it is AppRoutes.Start
                                }

                                if (startIndex >= 0) {
                                    val startRoute =
                                        backStack[startIndex] as AppRoutes.Start

                                    val user = RegisteredUser(
                                        name = name.trim(),
                                        email = email.trim(),
                                        password = password,
                                    )
                                    AppSession.user = user

                                    backStack[startIndex] = AppRoutes.Start(
                                        profile = UserProfile(
                                            name = user.name,
                                            email = user.email,
                                        ),
                                        profileVersion =
                                            startRoute.profileVersion + 1,
                                    )

                                    while (backStack.lastIndex > startIndex) {
                                        backStack.removeAt(backStack.lastIndex)
                                    }
                                }
                            }
                        },
                        onBackClick = {
                            if (backStack.lastOrNull() == route) {
                                navigateBack()
                            }
                        },
                    )
                }

                entry<AppRoutes.Content> { route ->
                    ScreenLifecycleLogger(
                        screenName = "ContentFragment",
                    )

                    contentScreen {
                        if (backStack.lastOrNull() == route) {
                            backStack.add(
                                AppRoutes.Settings(
                                    profile = route.profile,
                                ),
                            )
                        }
                    }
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
                            if (backStack.lastOrNull() == route) {
                                navigateBack()
                            }
                        },
                        onThemeSelected = { selectedTheme ->
                            if (backStack.lastOrNull() == route) {
                                onThemeSelected(selectedTheme)
                            }
                        },
                        onAccentSelected = { selectedAccent ->
                            if (backStack.lastOrNull() == route) {
                                onAccentSelected(selectedAccent)
                            }
                        },
                        onTextScaleSelected = { selectedTextScale ->
                            if (backStack.lastOrNull() == route) {
                                onTextScaleSelected(selectedTextScale)
                            }
                        },
                        onLanguageSelected = { selectedLanguage ->
                            if (backStack.lastOrNull() == route) {
                                onLanguageSelected(selectedLanguage)
                            }
                        },
                        backupContent = backupContent,
                    )
                }
            },
        )
    }
}