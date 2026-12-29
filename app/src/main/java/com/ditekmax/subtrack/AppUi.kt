package com.ditekmax.subtrack

import android.content.res.Configuration
import android.util.Patterns
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ditekmax.subtrack.ui.theme.SubTrackBackground
import com.ditekmax.subtrack.ui.theme.SubTrackTheme

@Composable
fun ScreenFrame(
    content: @Composable (Modifier) -> Unit,
) {
    SubTrackBackground {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
        ) { padding ->
            content(
                Modifier
                    .padding(padding)
                    .consumeWindowInsets(padding),
            )
        }
    }
}

enum class AuthMode {
    LOGIN,
    REGISTER,
}

@Composable
fun AuthScreen(
    mode: AuthMode,
    profile: UserProfile?,
    profileVersion: Int,
    errorRes: Int?,
    onEdit: () -> Unit,
    onSubmit: (String, String, String) -> Unit,
    onSecondary: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val registration = mode == AuthMode.REGISTER
    val tagPrefix = if (registration) "registration" else "start"

    var name by rememberSaveable {
        mutableStateOf("")
    }
    var email by rememberSaveable {
        mutableStateOf(profile?.email.orEmpty())
    }
    var password by remember {
        mutableStateOf("")
    }
    var passwordVisible by remember {
        mutableStateOf(false)
    }
    var showValidation by rememberSaveable {
        mutableStateOf(false)
    }

    val focusManager = LocalFocusManager.current

    LaunchedEffect(profileVersion) {
        if (mode == AuthMode.LOGIN && profileVersion > 0) {
            email = profile?.email.orEmpty()
            password = ""
            passwordVisible = false
            showValidation = false
        }
    }

    val nameError = if (registration && name.isBlank()) {
        R.string.required_name
    } else {
        null
    }

    val emailError = when {
        email.trim().isEmpty() -> R.string.required_email
        !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() ->
            R.string.invalid_email

        else -> null
    }

    val passwordError = when {
        password.isBlank() -> R.string.required_password
        registration && password.length < 8 -> R.string.short_password
        else -> null
    }

    fun submit() {
        showValidation = true

        if (
            nameError == null &&
            emailError == null &&
            passwordError == null
        ) {
            focusManager.clearFocus()

            onSubmit(
                name.trim(),
                email.trim(),
                password,
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .padding(horizontal = 22.dp)
            .testTag("$tagPrefix-screen"),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(
                    top = if (registration) 39.dp else 62.dp,
                    bottom = 24.dp,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(R.drawable.logo_subtrack),
                contentDescription = stringResource(
                    R.string.logo_description,
                ),
                modifier = Modifier.size(76.dp),
            )

            Spacer(Modifier.height(20.dp))

            Text(
                text = stringResource(
                    if (registration) {
                        R.string.registration
                    } else {
                        R.string.login
                    },
                ),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )

            if (!registration && profile != null) {
                Text(
                    text = stringResource(
                        R.string.welcome_back,
                        profile.name,
                    ),
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .testTag("start-greeting"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(Modifier.height(33.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                if (registration) {
                    AuthField(
                        value = name,
                        onValueChange = {
                            name = it
                            onEdit()
                        },
                        labelRes = R.string.name,
                        fieldTag = "registration-name",
                        errorRes = if (showValidation) {
                            nameError
                        } else {
                            null
                        },
                        keyboardType = KeyboardType.Text,
                    )
                }

                AuthField(
                    value = email,
                    onValueChange = {
                        email = it
                        onEdit()
                    },
                    labelRes = R.string.email,
                    fieldTag = "$tagPrefix-email",
                    hintRes = R.string.email_hint,
                    errorRes = if (showValidation) {
                        emailError
                    } else {
                        null
                    },
                    keyboardType = KeyboardType.Email,
                )

                AuthField(
                    value = password,
                    onValueChange = {
                        password = it
                        onEdit()
                    },
                    labelRes = R.string.password,
                    fieldTag = "$tagPrefix-password",
                    hintRes = if (registration) {
                        R.string.password_hint
                    } else {
                        null
                    },
                    errorRes = if (showValidation) {
                        passwordError
                    } else {
                        null
                    },
                    keyboardType = KeyboardType.Password,
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                passwordVisible = !passwordVisible
                            },
                        ) {
                            Icon(
                                painter = painterResource(
                                    if (passwordVisible) {
                                        R.drawable.ic_eye_off
                                    } else {
                                        R.drawable.ic_eye
                                    },
                                ),
                                contentDescription = stringResource(
                                    if (passwordVisible) {
                                        R.string.hide_password
                                    } else {
                                        R.string.show_password
                                    },
                                ),
                                modifier = Modifier.size(21.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                    onDone = ::submit,
                )
            }

            if (errorRes != null) {
                Text(
                    text = stringResource(errorRes),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .testTag("$tagPrefix-error"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }

        Button(
            onClick = ::submit,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .testTag("$tagPrefix-submit"),
            shape = RoundedCornerShape(26.dp),
        ) {
            Text(
                text = stringResource(
                    if (registration) {
                        R.string.create_account
                    } else {
                        R.string.sign_in
                    },
                ),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight(750),
                ),
            )
        }

        Spacer(Modifier.height(9.dp))

        TextButton(
            onClick = onSecondary,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag(
                    if (registration) "registration-back" else "start-register",
                ),
            shape = RoundedCornerShape(26.dp),
        ) {
            Text(
                text = stringResource(
                    if (registration) {
                        R.string.sign_in
                    } else {
                        R.string.create_account
                    },
                ),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 13.sp,
                ),
            )
        }

        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun AuthField(
    value: String,
    onValueChange: (String) -> Unit,
    labelRes: Int,
    fieldTag: String,
    keyboardType: KeyboardType,
    hintRes: Int? = null,
    errorRes: Int? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: (@Composable () -> Unit)? = null,
    onDone: (() -> Unit)? = null,
) {
    val textStyle = MaterialTheme.typography.bodyMedium.copy(
        fontSize = 14.sp,
        lineHeight = 20.sp,
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .testTag(fieldTag),
            singleLine = true,
            isError = errorRes != null,
            shape = RoundedCornerShape(26.dp),
            textStyle = textStyle,
            placeholder = {
                if (hintRes != null) {
                    Text(
                        text = stringResource(hintRes),
                        style = textStyle,
                    )
                }
            },
            trailingIcon = trailingIcon,
            visualTransformation = visualTransformation,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor =
                    MaterialTheme.colorScheme.surfaceContainerLowest,
                unfocusedContainerColor =
                    MaterialTheme.colorScheme.surfaceContainerLowest,
                errorContainerColor =
                    MaterialTheme.colorScheme.surfaceContainerLowest,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                errorBorderColor = MaterialTheme.colorScheme.error,
            ),
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = if (onDone == null) {
                    ImeAction.Next
                } else {
                    ImeAction.Done
                },
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    onDone?.invoke()
                },
            ),
        )

        if (errorRes != null) {
            Text(
                text = stringResource(errorRes),
                modifier = Modifier.testTag("$fieldTag-error"),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                ),
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Preview(
    name = "Вход — светлая тема",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    widthDp = 360,
    heightDp = 800,
)
@Preview(
    name = "Вход — тёмная тема",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    widthDp = 360,
    heightDp = 800,
)
@Composable
private fun LoginPreview() {
    AuthPreview(AuthMode.LOGIN)
}

@Preview(
    name = "Регистрация",
    widthDp = 360,
    heightDp = 800,
)
@Composable
private fun RegistrationPreview() {
    AuthPreview(AuthMode.REGISTER)
}

@Composable
private fun AuthPreview(
    mode: AuthMode,
) {
    SubTrackTheme {
        ScreenFrame { modifier ->
            AuthScreen(
                mode = mode,
                profile = null,
                profileVersion = 0,
                errorRes = null,
                onEdit = {},
                onSubmit = { _, _, _ -> },
                onSecondary = {},
                modifier = modifier,
            )
        }
    }
}