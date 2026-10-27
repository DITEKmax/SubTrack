package com.ditekmax.subtrack

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun RegistrationFragment(
    onRegister: (String, String, String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AuthScreen(
        mode = AuthMode.REGISTER,
        profile = null,
        profileVersion = 0,
        errorRes = null,
        onEdit = {},
        onSubmit = { name, email, password ->
            onRegister(name, email, password)
        },
        onSecondary = onBackClick,
        modifier = modifier,
    )
}