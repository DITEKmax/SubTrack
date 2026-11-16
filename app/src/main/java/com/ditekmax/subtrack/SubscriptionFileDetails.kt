package com.ditekmax.subtrack

import android.text.format.Formatter
import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import com.ditekmax.subtrack.storage.SubscriptionExport
import com.ditekmax.subtrack.storage.SubscriptionFileInfo
import java.io.IOException
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.launch

private data class BackupStatus(
    val file: SubscriptionFileInfo?,
    val hasBackup: Boolean,
)

@Composable
fun SubscriptionFileDetails() {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val locale = LocalConfiguration.current.locales[0]
    val export = remember(appContext) {
        SubscriptionExport(appContext)
    }

    val scope = rememberCoroutineScope()
    var refresh by remember { mutableIntStateOf(0) }
    var working by remember { mutableStateOf(false) }
    var actionErrorRes by remember { mutableStateOf<Int?>(null) }

    fun runFileAction(
        errorRes: Int,
        action: suspend () -> Unit,
    ) {
        if (working) return

        working = true
        actionErrorRes = null

        scope.launch {
            try {
                action()
            } catch (error: IOException) {
                actionErrorRes = errorRes
                Log.e("SubTrackExport", "File operation failed", error)
            } catch (error: SecurityException) {
                actionErrorRes = errorRes
                Log.e("SubTrackExport", "Access to the file was denied", error)
            } finally {
                refresh++
                working = false
            }
        }
    }

    val result by produceState<Result<BackupStatus>?>(
        initialValue = null,
        key1 = export,
        key2 = refresh,
    ) {
        value = null

        value = try {
            Result.success(
                BackupStatus(
                    file = export.readFileInfo(),
                    hasBackup = export.hasBackup(),
                ),
            )
        } catch (error: IOException) {
            Result.failure(error)
        } catch (error: SecurityException) {
            Result.failure(error)
        }
    }

    val status = result?.getOrNull()
    val file = status?.file

    val detailsText = when {
        working || result == null -> stringResource(R.string.network_loading)
        result?.isFailure == true -> stringResource(R.string.export_info_error)
        file == null -> stringResource(R.string.export_file_missing)
        else -> {
            val unknown = stringResource(R.string.export_info_unknown)

            val size = file.sizeBytes?.let {
                Formatter.formatShortFileSize(context, it)
            } ?: unknown

            val date = file.addedAtSeconds?.let {
                DateFormat.getDateTimeInstance(
                    DateFormat.MEDIUM,
                    DateFormat.SHORT,
                    locale,
                ).format(Date(it * 1_000L))
            } ?: unknown

            stringResource(
                R.string.export_file_details,
                file.name,
                file.directory.ifBlank { unknown },
                size,
                date,
            )
        }
    }

    Text(
        text = detailsText,
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.onBackground,
        style = MaterialTheme.typography.bodyMedium.copy(
            lineHeight = 21.sp,
        ),
    )

    actionErrorRes?.let { errorRes ->
        Text(
            text = stringResource(errorRes),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
        )
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
    ) {
        TextButton(
            modifier = Modifier.fillMaxWidth(),
            enabled = status?.hasBackup == true && file == null && !working,
            onClick = {
                runFileAction(R.string.export_restore_error) {
                    export.restoreBackup()
                }
            },
        ) {
            Text(
                text = stringResource(R.string.backup_restore),
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        TextButton(
            modifier = Modifier.fillMaxWidth(),
            enabled = file != null && !working,
            onClick = {
                runFileAction(R.string.export_delete_error) {
                    export.deleteWithBackup()
                }
            },
        ) {
            Text(
                text = stringResource(R.string.export_delete_file),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}