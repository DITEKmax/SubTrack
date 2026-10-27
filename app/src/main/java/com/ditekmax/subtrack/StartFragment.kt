package com.ditekmax.subtrack

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun StartFragment(
    profile: RegisteredUser?,
    profileVersion: Int,
    errorRes: Int?,
    onEdit: () -> Unit,
    onSignIn: (String, String) -> Unit,
    onCreateAccount: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AuthScreen(
        mode = AuthMode.LOGIN,
        profile = profile,
        profileVersion = profileVersion,
        errorRes = errorRes,
        onEdit = onEdit,
        onSubmit = { _, email, password ->
            onSignIn(email, password)
        },
        onSecondary = onCreateAccount,
        modifier = modifier,
    )
}