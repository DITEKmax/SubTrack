package com.ditekmax.subtrack

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.ditekmax.subtrack.ui.theme.SubTrackTheme

class StartActivity : LoggedActivity() {

    private var profileVersion by mutableStateOf(0)
    private var errorRes by mutableStateOf<Int?>(null)
    private var isOpeningRegistration = false

    private val registrationLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data

            val name = data?.getStringExtra(
                RegistrationActivity.EXTRA_NAME,
            )
            val email = data?.getStringExtra(
                RegistrationActivity.EXTRA_EMAIL,
            )
            val password = data?.getStringExtra(
                RegistrationActivity.EXTRA_PASSWORD,
            )

            if (name != null && email != null && password != null) {
                AppSession.user = RegisteredUser(
                    name = name,
                    email = email,
                    password = password,
                )

                profileVersion++
                errorRes = null
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SubTrackTheme {
                ScreenFrame { modifier ->
                    AuthScreen(
                        mode = AuthMode.LOGIN,
                        profile = AppSession.user,
                        profileVersion = profileVersion,
                        errorRes = errorRes,
                        onEdit = { errorRes = null },
                        onSubmit = { _, email, password ->
                            logIn(email, password)
                        },
                        onSecondary = ::openRegistration,
                        modifier = modifier,
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        isOpeningRegistration = false
    }

    private fun openRegistration() {
        if (isOpeningRegistration || isFinishing) return

        errorRes = null
        isOpeningRegistration = true

        registrationLauncher.launch(
            Intent(
                this,
                RegistrationActivity::class.java,
            ),
        )
    }

    private fun logIn(
        email: String,
        password: String,
    ) {
        if (isOpeningRegistration || isFinishing) return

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

        val contentIntent = Intent(
            this,
            ContentActivity::class.java,
        ).apply {
            putExtra(ContentActivity.EXTRA_NAME, user.name)
            putExtra(ContentActivity.EXTRA_EMAIL, user.email)
        }

        startActivity(contentIntent)
        finish()
    }
}