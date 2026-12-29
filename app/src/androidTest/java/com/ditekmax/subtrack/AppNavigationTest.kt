package com.ditekmax.subtrack

import android.content.res.Resources
import androidx.activity.ComponentActivity
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ditekmax.subtrack.model.BillingPeriod
import com.ditekmax.subtrack.model.Subscription
import com.ditekmax.subtrack.ui.theme.SubTrackTheme
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppNavigationTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private var previousUser: RegisteredUser? = null
    private lateinit var appearance: MutableState<AppearanceSettings>
    private lateinit var contentState: FakeContentState
    private lateinit var themedResources: Resources

    @Before
    fun clearSession() {
        composeRule.runOnUiThread {
            previousUser = AppSession.user
            AppSession.user = null
        }
    }

    @After
    fun restoreSession() {
        composeRule.runOnUiThread {
            AppSession.user = previousUser
        }
    }

    @Test
    fun missingAccountKeepsLoginScreenVisible() {
        launchApp()
        enterStartCredentials(
            email = USER_EMAIL,
            password = USER_PASSWORD,
        )

        composeRule.onNodeWithTag("start-submit")
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("start-error").assertTextEquals(
            themedResources.getString(R.string.account_missing),
        )
        composeRule.onNodeWithTag("start-screen").assertExists()
    }

    @Test
    fun registrationReturnsToStartWithProfile() {
        launchApp()
        registerUser()

        composeRule.onNodeWithTag("start-greeting").assertTextEquals(
            themedResources.getString(R.string.welcome_back, USER_NAME),
        )
        composeRule.onNodeWithTag("start-email").assertTextEquals(USER_EMAIL)
        composeRule.onNodeWithTag("registration-screen").assertDoesNotExist()
    }

    @Test
    fun registeredUserCanSignInAndSeeSubscriptions() {
        launchApp()
        registerUser()
        signIn()

        scrollToContentTag("subscription-1")
        composeRule.onNodeWithTag("subscription-1").assertExists()
    }

    @Test
    fun networkErrorShowsSavedSubscriptionAndSavedDataMessage() {
        launchApp(errorRes = R.string.network_error)
        registerUser()
        signIn()

        scrollToContentTag("subscription-1")
        composeRule.onNodeWithTag("subscription-1").assertExists()

        scrollToContentTag("content-saved")
        composeRule.onNodeWithTag("content-saved").assertTextEquals(
            themedResources.getString(R.string.subscriptions_saved_data),
        )

        scrollToContentTag("content-error")
        composeRule.onNodeWithTag("content-error").assertTextEquals(
            themedResources.getString(R.string.network_error),
        )
    }

    @Test
    fun networkErrorWithoutSubscriptionsCanRetry() {
        launchApp(
            items = emptyList(),
            errorRes = R.string.network_error,
        )
        registerUser()
        signIn()

        scrollToContentTag("content-error")
        composeRule.onNodeWithTag("content-error").assertTextEquals(
            themedResources.getString(R.string.network_error),
        )
        composeRule.onNodeWithTag("subscription-1").assertDoesNotExist()

        scrollToContentTag("content-retry")
        composeRule.onNodeWithTag("content-retry").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("content-error").assertDoesNotExist()
        scrollToContentTag("subscription-1")
        composeRule.onNodeWithTag("subscription-1").assertExists()
    }

    @Test
    fun unexpectedFailureShowsLoadError() {
        launchApp(
            items = emptyList(),
            errorRes = R.string.network_load_error,
        )
        registerUser()
        signIn()

        scrollToContentTag("content-error")
        composeRule.onNodeWithTag("content-error").assertTextEquals(
            themedResources.getString(R.string.network_load_error),
        )
    }

    @Test
    fun appearanceSelectionsRemainAfterBackNavigation() {
        launchApp()
        registerUser()
        signIn()
        openSettings()

        selectOption("settings-theme", "DARK")
        selectOption("settings-accent", "GRAPHITE")
        selectOption("settings-text", "LARGE")
        selectOption("settings-language", "ENGLISH")

        composeRule.onNodeWithTag("settings-back")
            .performScrollTo()
            .performClick()
        composeRule.waitForIdle()
        openSettings()

        assertSelected("settings-theme", "DARK")
        assertSelected("settings-accent", "GRAPHITE")
        assertSelected("settings-text", "LARGE")
        assertSelected("settings-language", "ENGLISH")
    }

    private fun launchApp(
        items: List<Subscription> = listOf(SAMPLE_SUBSCRIPTION),
        errorRes: Int? = null,
    ) {
        appearance = mutableStateOf(
            AppearanceSettings(themeMode = ThemeMode.LIGHT),
        )
        contentState = FakeContentState(
            items = items,
            errorRes = errorRes,
        )

        composeRule.setContent {
            SubTrackTheme(appearanceOverride = appearance.value) {
                val context = LocalContext.current
                SideEffect {
                    themedResources = context.resources
                }

                AppNavigation(
                    onExit = {},
                    onThemeSelected = { selected ->
                        appearance.value = appearance.value.copy(
                            themeMode = selected,
                        )
                    },
                    onAccentSelected = { selected ->
                        appearance.value = appearance.value.copy(
                            accentMode = selected,
                        )
                    },
                    onTextScaleSelected = { selected ->
                        appearance.value = appearance.value.copy(
                            textScale = selected,
                        )
                    },
                    onLanguageSelected = { selected ->
                        appearance.value = appearance.value.copy(
                            language = selected,
                        )
                    },
                    contentScreen = { onSettingsClick ->
                        ContentScreen(
                            subscriptions = contentState.items.value,
                            onSettingsClick = onSettingsClick,
                            isLoading = false,
                            errorRes = contentState.errorRes.value,
                            hasMore = false,
                            onRefresh = {},
                            onLoadMore = {},
                            onRetry = {
                                contentState.items.value =
                                    listOf(SAMPLE_SUBSCRIPTION)
                                contentState.errorRes.value = null
                            },
                        )
                    },
                    backupContent = {},
                )
            }
        }

        composeRule.waitForIdle()
    }

    private fun registerUser() {
        composeRule.onNodeWithTag("start-register").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("registration-name")
            .performScrollTo()
            .performTextInput(USER_NAME)
        composeRule.onNodeWithTag("registration-email")
            .performScrollTo()
            .performTextInput(USER_EMAIL)
        composeRule.onNodeWithTag("registration-password")
            .performScrollTo()
            .performTextInput(USER_PASSWORD)

        composeRule.onNodeWithTag("registration-submit")
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("start-screen").assertExists()
        composeRule.onNodeWithTag("registration-screen").assertDoesNotExist()
    }

    private fun signIn() {
        enterStartCredentials(
            email = USER_EMAIL,
            password = USER_PASSWORD,
        )

        composeRule.onNodeWithTag("start-submit")
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("content-screen").assertExists()
    }

    private fun enterStartCredentials(
        email: String,
        password: String,
    ) {
        composeRule.onNodeWithTag("start-email")
            .performScrollTo()
            .performTextReplacement(email)
        composeRule.onNodeWithTag("start-password")
            .performScrollTo()
            .performTextReplacement(password)
    }

    private fun openSettings() {
        scrollToContentTag("content-settings")
        composeRule.onNodeWithTag("content-settings").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings-screen").assertExists()
    }

    private fun selectOption(
        rowTag: String,
        optionName: String,
    ) {
        composeRule.onNodeWithTag(rowTag)
            .performScrollTo()
            .performClick()
        composeRule.onNodeWithTag("$rowTag-$optionName").performClick()
        composeRule.waitForIdle()
    }

    private fun assertSelected(
        rowTag: String,
        optionName: String,
    ) {
        composeRule.onNodeWithTag(rowTag)
            .performScrollTo()
            .performClick()
        composeRule.onNodeWithTag("$rowTag-$optionName").assertIsSelected()
        composeRule.onNodeWithTag("settings-dialog-cancel").performClick()
        composeRule.waitForIdle()
    }

    private fun scrollToContentTag(tag: String) {
        composeRule.onNodeWithTag("content-screen")
            .performScrollToNode(hasTestTag(tag))
    }

    private class FakeContentState(
        items: List<Subscription>,
        errorRes: Int?,
    ) {
        val items = mutableStateOf(items)
        val errorRes = mutableStateOf(errorRes)
    }

    private companion object {
        const val USER_NAME = "Ada Lovelace"
        const val USER_EMAIL = "ada@example.com"
        const val USER_PASSWORD = "correct-horse-battery"

        val SAMPLE_SUBSCRIPTION = Subscription(
            id = 1,
            name = "Video Plus",
            price = "$9.99",
            period = BillingPeriod.MONTHLY,
            paymentDate = "2026-12-01",
            icon = "video",
        )
    }
}