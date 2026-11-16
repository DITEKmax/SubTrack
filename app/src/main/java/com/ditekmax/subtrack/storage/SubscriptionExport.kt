package com.ditekmax.subtrack.storage

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import com.ditekmax.subtrack.model.Subscription
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.io.OutputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

data class SubscriptionFileInfo(
    val name: String,
    val directory: String,
    val sizeBytes: Long?,
    val addedAtSeconds: Long?,
)

class SubscriptionExport(
    context: Context,
) {
    private val appContext = context.applicationContext
    private val resolver = appContext.contentResolver
    private val preferences = appContext.getSharedPreferences(
        "subscription_export",
        Context.MODE_PRIVATE,
    )

    private val backupFile = File(
        appContext.filesDir,
        "subtrack_4_backup.txt",
    )

    private val downloads = MediaStore.Downloads.getContentUri(
        MediaStore.VOLUME_EXTERNAL_PRIMARY,
    )

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    suspend fun createIfMissing(
        subscriptions: List<Subscription>,
    ): Uri? = withContext(Dispatchers.IO) {
        exportLock.withLock {
            val savedUri = preferences.getString(FILE_URI_KEY, null)
                ?.let(Uri::parse)

            if (savedUri != null && exists(savedUri)) {
                return@withLock savedUri
            }

            if (backupFile.isFile) {
                return@withLock null
            }

            val text = json.encodeToString(subscriptions)

            val uri = createFile { output ->
                output.write(text.toByteArray(Charsets.UTF_8))
            }

            saveFileUri(uri)
            uri
        }
    }

    suspend fun readSavedSubscriptions(): List<Subscription> =
        withContext(Dispatchers.IO) {
            exportLock.withLock {
                val uri = preferences.getString(FILE_URI_KEY, null)
                    ?.let(Uri::parse)

                val exported = uri?.let { fileUri ->
                    readSubscriptions {
                        resolver.openInputStream(fileUri)
                            ?.bufferedReader(Charsets.UTF_8)
                            ?.use { it.readText() }
                    }
                }

                if (!exported.isNullOrEmpty()) {
                    return@withLock exported
                }

                readSubscriptions {
                    backupFile.takeIf { it.isFile }
                        ?.readText(Charsets.UTF_8)
                }.orEmpty()
            }
        }

    private fun readSubscriptions(
        readText: () -> String?,
    ): List<Subscription>? {
        return try {
            val text = readText() ?: return null
            json.decodeFromString<List<Subscription>>(text)
        } catch (error: FileNotFoundException) {
            null
        } catch (error: IOException) {
            Log.w("SubTrackExport", "Could not read saved subscriptions", error)
            null
        } catch (error: SecurityException) {
            Log.w("SubTrackExport", "Could not access saved subscriptions", error)
            null
        } catch (error: SerializationException) {
            Log.w("SubTrackExport", "Invalid saved subscriptions JSON", error)
            null
        }
    }

    suspend fun readFileInfo(): SubscriptionFileInfo? =
        withContext(Dispatchers.IO) {
            exportLock.withLock {
                val uri = preferences.getString(FILE_URI_KEY, null)
                    ?.let(Uri::parse)
                    ?: return@withLock null

                val columns = arrayOf(
                    MediaStore.MediaColumns.DISPLAY_NAME,
                    MediaStore.MediaColumns.RELATIVE_PATH,
                    MediaStore.MediaColumns.SIZE,
                    MediaStore.MediaColumns.DATE_ADDED,
                )

                val cursor = resolver.query(
                    uri,
                    columns,
                    null,
                    null,
                    null,
                ) ?: throw IOException("Could not read subscriptions file metadata")

                cursor.use {
                    if (!it.moveToFirst()) {
                        null
                    } else {
                        SubscriptionFileInfo(
                            name = it.getString(0),
                            directory = it.getString(1).orEmpty(),
                            sizeBytes = if (it.isNull(2)) null else it.getLong(2),
                            addedAtSeconds = if (it.isNull(3)) {
                                null
                            } else {
                                it.getLong(3).takeIf { seconds -> seconds > 0L }
                            },
                        )
                    }
                }
            }
        }

    suspend fun hasBackup(): Boolean = withContext(Dispatchers.IO) {
        exportLock.withLock {
            backupFile.isFile
        }
    }

    suspend fun deleteWithBackup() = withContext(Dispatchers.IO) {
        exportLock.withLock {
            val uri = preferences.getString(FILE_URI_KEY, null)
                ?.let(Uri::parse)
                ?: throw IOException("Subscriptions file URI is missing")

            if (!exists(uri)) {
                throw IOException("Subscriptions file no longer exists")
            }

            val temporaryFile = File.createTempFile(
                "subtrack_backup_",
                ".tmp",
                appContext.filesDir,
            )

            try {
                val input = resolver.openInputStream(uri)
                    ?: throw IOException("Could not open the subscriptions file")

                input.use { source ->
                    temporaryFile.outputStream().use { target ->
                        source.copyTo(target)
                        target.fd.sync()
                    }
                }

                Files.move(
                    temporaryFile.toPath(),
                    backupFile.toPath(),
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING,
                )

                if (resolver.delete(uri, null, null) != 1) {
                    throw IOException("Could not delete the subscriptions file")
                }
            } finally {
                temporaryFile.delete()
            }
        }
    }

    suspend fun restoreBackup() = withContext(Dispatchers.IO) {
        exportLock.withLock {
            if (!backupFile.isFile) {
                throw IOException("Subscriptions backup is missing")
            }

            val savedUri = preferences.getString(FILE_URI_KEY, null)
                ?.let(Uri::parse)

            if (savedUri != null && exists(savedUri)) {
                throw IOException("Subscriptions file already exists")
            }

            val restoredUri = createFile { output ->
                backupFile.inputStream().use { input ->
                    input.copyTo(output)
                }
            }

            saveFileUri(restoredUri)

            if (!backupFile.delete()) {
                throw IOException("File restored, but the internal backup could not be removed")
            }
        }
    }

    private fun saveFileUri(uri: Uri) {
        val saved = preferences.edit()
            .putString(FILE_URI_KEY, uri.toString())
            .commit()

        if (!saved) {
            val error = IOException("Could not save the subscriptions file URI")
            cleanUp(uri, error)
            throw error
        }
    }

    private fun exists(uri: Uri): Boolean {
        val cursor = resolver.query(
            uri,
            arrayOf(MediaStore.MediaColumns._ID),
            null,
            null,
            null,
        ) ?: throw IOException("Could not check the subscriptions file")

        return cursor.use { it.moveToFirst() }
    }

    private fun createFile(
        writeContent: (OutputStream) -> Unit,
    ): Uri {
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, FILE_NAME)
            put(MediaStore.MediaColumns.MIME_TYPE, "text/plain")
            put(
                MediaStore.MediaColumns.RELATIVE_PATH,
                Environment.DIRECTORY_DOWNLOADS,
            )
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }

        val uri = resolver.insert(downloads, values)
            ?: throw IOException("Could not create the subscriptions file")

        try {
            val output = resolver.openOutputStream(uri, "w")
                ?: throw IOException("Could not open the subscriptions file")

            output.use { stream ->
                writeContent(stream)
            }

            val publishedValues = ContentValues().apply {
                put(MediaStore.MediaColumns.IS_PENDING, 0)
            }

            if (resolver.update(uri, publishedValues, null, null) != 1) {
                throw IOException("Could not publish the subscriptions file")
            }

            return uri
        } catch (error: Exception) {
            cleanUp(uri, error)
            throw error
        }
    }

    private fun cleanUp(uri: Uri, error: Exception) {
        try {
            resolver.delete(uri, null, null)
        } catch (cleanupError: Exception) {
            error.addSuppressed(cleanupError)
        }
    }

    private companion object {
        const val FILE_NAME = "subtrack_4.txt"
        const val FILE_URI_KEY = "file_uri"
        val exportLock = Mutex()
    }
}