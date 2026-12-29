package com.ditekmax.subtrack

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ditekmax.subtrack.ui.theme.SubTrackTheme

private enum class OpenSetting {
    THEME,
    ACCENT,
    TEXT,
    LANGUAGE,
}

@Composable
fun SettingsFragment(
    userName: String,
    userEmail: String,
    settings: AppearanceSettings,
    onBackClick: () -> Unit,
    onThemeSelected: (ThemeMode) -> Unit,
    onAccentSelected: (AccentMode) -> Unit,
    onTextScaleSelected: (TextScale) -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier,
    backupContent: @Composable () -> Unit = { SubscriptionFileDetails() },
) {
    var openedSetting by remember {
        mutableStateOf<OpenSetting?>(null)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 21.dp, vertical = 12.dp)
            .testTag("settings-screen"),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                modifier = Modifier.testTag("settings-back"),
                onClick = onBackClick,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_left),
                    contentDescription = stringResource(
                        R.string.back_to_subscriptions,
                    ),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }

            Text(
                text = stringResource(R.string.settings),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 7.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(66.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primary.copy(
                            alpha = 0.12f,
                        ),
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = userName.take(1).uppercase(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Text(
                    text = userName,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 18.sp,
                        lineHeight = 24.sp,
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                )

                Text(
                    text = userEmail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Column {
            SectionTitle(R.string.appearance)

            SettingRow(
                rowTag = "settings-theme",
                titleRes = R.string.theme,
                valueRes = settings.themeMode.labelRes,
                onClick = { openedSetting = OpenSetting.THEME },
            )
            SettingRow(
                rowTag = "settings-accent",
                titleRes = R.string.accent,
                valueRes = settings.accentMode.labelRes,
                onClick = { openedSetting = OpenSetting.ACCENT },
            )
            SettingRow(
                rowTag = "settings-text",
                titleRes = R.string.text_size,
                valueRes = settings.textScale.labelRes,
                onClick = { openedSetting = OpenSetting.TEXT },
            )
            SettingRow(
                rowTag = "settings-language",
                titleRes = R.string.language,
                valueRes = settings.language.labelRes,
                onClick = { openedSetting = OpenSetting.LANGUAGE },
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SectionTitle(R.string.backup)
            backupContent()
        }
    }

    when (openedSetting) {
        OpenSetting.THEME -> ChoiceDialog(
            titleRes = R.string.theme,
            tagPrefix = "settings-theme",
            options = ThemeMode.entries.toList(),
            selected = settings.themeMode,
            labelRes = { it.labelRes },
            onSelect = {
                onThemeSelected(it)
                openedSetting = null
            },
            onDismiss = { openedSetting = null },
        )

        OpenSetting.ACCENT -> ChoiceDialog(
            titleRes = R.string.accent,
            tagPrefix = "settings-accent",
            options = AccentMode.entries.toList(),
            selected = settings.accentMode,
            labelRes = { it.labelRes },
            onSelect = {
                onAccentSelected(it)
                openedSetting = null
            },
            onDismiss = { openedSetting = null },
        )

        OpenSetting.TEXT -> ChoiceDialog(
            titleRes = R.string.text_size,
            tagPrefix = "settings-text",
            options = TextScale.entries.toList(),
            selected = settings.textScale,
            labelRes = { it.labelRes },
            onSelect = {
                onTextScaleSelected(it)
                openedSetting = null
            },
            onDismiss = { openedSetting = null },
        )

        OpenSetting.LANGUAGE -> ChoiceDialog(
            titleRes = R.string.language,
            tagPrefix = "settings-language",
            options = AppLanguage.entries.toList(),
            selected = settings.language,
            labelRes = { it.labelRes },
            onSelect = {
                onLanguageSelected(it)
                openedSetting = null
            },
            onDismiss = { openedSetting = null },
        )

        null -> Unit
    }
}

@Composable
private fun SectionTitle(
    labelRes: Int,
) {
    Text(
        text = stringResource(labelRes),
        modifier = Modifier.padding(bottom = 4.dp),
        style = MaterialTheme.typography.bodySmall.copy(
            fontSize = 11.sp,
            lineHeight = 16.sp,
        ),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun SettingRow(
    rowTag: String,
    titleRes: Int,
    valueRes: Int,
    onClick: () -> Unit,
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    role = Role.Button,
                    onClick = onClick,
                )
                .heightIn(min = 49.dp)
                .padding(vertical = 13.dp)
                .testTag(rowTag),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(titleRes),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                ),
                color = MaterialTheme.colorScheme.onBackground,
            )

            Text(
                text = stringResource(valueRes),
                modifier = Modifier.widthIn(max = 140.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Icon(
                painter = painterResource(R.drawable.ic_right),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        HorizontalDivider(
            color = MaterialTheme.colorScheme.outline,
            thickness = 1.dp,
        )
    }
}

@Composable
private fun <T : Enum<T>> ChoiceDialog(
    titleRes: Int,
    tagPrefix: String,
    options: List<T>,
    selected: T,
    labelRes: (T) -> Int,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        title = {
            Text(
                text = stringResource(titleRes),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 20.sp,
                    lineHeight = 27.sp,
                ),
            )
        },
        text = {
            Column {
                options.forEach { option ->
                    val selectedOption = option == selected

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = selectedOption,
                                role = Role.RadioButton,
                                onClick = { onSelect(option) },
                            )
                            .heightIn(min = 49.dp)
                            .padding(vertical = 8.dp)
                            .testTag("$tagPrefix-${option.name}"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(labelRes(option)),
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (selectedOption) {
                                    FontWeight(750)
                                } else {
                                    FontWeight.Normal
                                },
                            ),
                        )

                        RadioButton(
                            selected = selectedOption,
                            onClick = null,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                modifier = Modifier.testTag("settings-dialog-cancel"),
                onClick = onDismiss,
            ) {
                Text(
                    text = stringResource(R.string.cancel),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        },
    )
}

/*
@Preview(
    name = "Настройки — светлая тема",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    widthDp = 360,
    heightDp = 800,
)
@Preview(
    name = "Настройки — тёмная тема",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    widthDp = 360,
    heightDp = 800,
)
@Composable
private fun SettingsPreview() {
    SubTrackTheme {
        ScreenFrame { modifier ->
            SettingsFragment(
                userName = "Максим",
                userEmail = "maxim@example.com",
                settings = LocalAppearanceSettings.current,
                onBackClick = {},
                onThemeSelected = {},
                onAccentSelected = {},
                onTextScaleSelected = {},
                onLanguageSelected = {},
                modifier = modifier,
            )
        }
    }
}

*/