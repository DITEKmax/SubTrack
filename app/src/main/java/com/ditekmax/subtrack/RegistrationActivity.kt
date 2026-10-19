package com.ditekmax.subtrack

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ditekmax.subtrack.ui.theme.SubTrackTheme

class RegistrationActivity : LoggedActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SubTrackTheme {
                ScreenFrame { modifier ->
                    AuthScreen(
                        mode = AuthMode.REGISTER,
                        profile = null,
                        profileVersion = 0,
                        errorRes = null,
                        onEdit = {},
                        onSubmit = { name, email, password ->
                            register(name, email, password)
                        },
                        onSecondary = {
                            setResult(RESULT_CANCELED)
                            finish()
                        },
                        modifier = modifier,
                    )
                }
            }
        }
    }

    private fun register(
        name: String,
        email: String,
        password: String,
    ) {
        if (isFinishing) return

        val result = Intent()
            .putExtra(EXTRA_NAME, name)
            .putExtra(EXTRA_EMAIL, email)
            .putExtra(EXTRA_PASSWORD, password)

        setResult(RESULT_OK, result)
        finish()
    }

    companion object {
        const val EXTRA_NAME =
            "com.ditekmax.subtrack.extra.REGISTRATION_NAME"
        const val EXTRA_EMAIL =
            "com.ditekmax.subtrack.extra.REGISTRATION_EMAIL"
        const val EXTRA_PASSWORD =
            "com.ditekmax.subtrack.extra.REGISTRATION_PASSWORD"
    }
}