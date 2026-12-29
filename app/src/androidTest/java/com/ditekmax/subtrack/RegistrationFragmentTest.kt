package com.ditekmax.subtrack

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ditekmax.subtrack.ui.theme.SubTrackTheme
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RegistrationFragmentTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var registrationCalled = false

    @Before
    fun setUp() {
        registrationCalled = false

        composeRule.setContent {
            SubTrackTheme(
                appearanceOverride = AppearanceSettings(
                    themeMode = ThemeMode.LIGHT,
                ),
            ) {
                ScreenFrame { modifier ->
                    RegistrationFragment(
                        onRegister = { _, _, _ ->
                            registrationCalled = true
                        },
                        onBackClick = {},
                        modifier = modifier,
                    )
                }
            }
        }
    }

    @Test
    fun emptyFormShowsAllRequiredErrors() {
        composeRule.onNodeWithTag("registration-submit")
            .performSemanticsAction(SemanticsActions.OnClick)

        composeRule.onNodeWithTag("registration-name-error")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithTag("registration-email-error")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithTag("registration-password-error")
            .performScrollTo()
            .assertIsDisplayed()

        composeRule.runOnIdle {
            assertFalse(registrationCalled)
        }
    }

    @Test
    fun nameOnlyShowsEmailAndPasswordErrors() {
        composeRule.onNodeWithTag("registration-name")
            .performScrollTo()
            .performTextInput("Ada")

        composeRule.onNodeWithTag("registration-submit")
            .performSemanticsAction(SemanticsActions.OnClick)

        composeRule.onNodeWithTag("registration-name-error")
            .assertDoesNotExist()
        composeRule.onNodeWithTag("registration-email-error")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithTag("registration-password-error")
            .performScrollTo()
            .assertIsDisplayed()

        composeRule.runOnIdle {
            assertFalse(registrationCalled)
        }
    }

    @Test
    fun invalidEmailAndShortPasswordShowTheirErrors() {
        composeRule.onNodeWithTag("registration-name")
            .performScrollTo()
            .performTextInput("Ada")
        composeRule.onNodeWithTag("registration-email")
            .performScrollTo()
            .performTextInput("invalid")
        composeRule.onNodeWithTag("registration-password")
            .performScrollTo()
            .performTextInput("short")

        composeRule.onNodeWithTag("registration-submit")
            .performSemanticsAction(SemanticsActions.OnClick)

        composeRule.onNodeWithTag("registration-name-error")
            .assertDoesNotExist()
        composeRule.onNodeWithTag("registration-email-error")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithTag("registration-password-error")
            .performScrollTo()
            .assertIsDisplayed()

        composeRule.runOnIdle {
            assertFalse(registrationCalled)
        }
    }
}