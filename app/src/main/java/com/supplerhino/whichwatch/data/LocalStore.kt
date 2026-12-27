package com.supplerhino.whichwatch.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/**
 * Everything WhichWatch knows lives in one private JSON file inside the app's files
 * directory, alongside watch photos in `watch-photos/` and `watch-thumbs/`. Saves go
 * to a temporary file first so a crash cannot leave a half-written library behind.
 */
class LocalStore(private val context: Context) {

    data class LoadResult(
        val data: AppData,
        val notice: String? = null,
    )

    suspend fun load(): LoadResult = withContext(Dispatchers.IO) {
        val file = dataFile()
        if (!file.exists()) return@withContext LoadResult(AppData())

        try {
            val available = PhotoStore(context).listFiles()
            LoadResult(BackupCodec.decodeStored(file.readText(Charsets.UTF_8), available))
        } catch (_: Exception) {
            val kept = keepUnreadableFile(file)
            LoadResult(
                data = AppData(),
                notice = if (kept) {
                    "Your saved library couldn't be read, so WhichWatch started fresh. The old file was kept on this device."
                } else {
                    "Your saved library couldn't be read, so WhichWatch started fresh."
                },
            )
        }
    }

    suspend fun save(data: AppData) = withContext(Dispatchers.IO) {
        val directory = context.filesDir
        if (!directory.exists() && !directory.mkdirs()) {
            throw IOException("The app's storage folder is unavailable.")
        }
        val target = dataFile()
        val temp = File(directory, "$DATA_FILE.tmp")
        val bytes = BackupCodec.encodeStored(data).toByteArray(Charsets.UTF_8)
        FileOutputStream(temp).use { output ->
            output.write(bytes)
            output.fd.sync()
        }
        try {
            try {
                Files.move(
                    temp.toPath(),
                    target.toPath(),
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE,
                )
            } catch (_: AtomicMoveNotSupportedException) {
                Files.move(temp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
            }
        } catch (error: Exception) {
            runCatching { temp.delete() }
            throw error
        }
    }

    suspend fun writeToUri(uri: Uri, text: String) = withContext(Dispatchers.IO) {
        val output = context.contentResolver.openOutputStream(uri, "wt")
            ?: throw IOException("The chosen file couldn't be opened for writing.")
        output.use { stream ->
            stream.write(text.toByteArray(Charsets.UTF_8))
            stream.flush()
        }
    }

    suspend fun readFromUri(uri: Uri): String = withContext(Dispatchers.IO) {
        val input = context.contentResolver.openInputStream(uri)
            ?: throw IOException("The chosen file couldn't be opened.")
        input.use { stream ->
            val output = ByteArrayOutputStream()
            val buffer = ByteArray(16 * 1024)
            var total = 0
            while (true) {
                val read = stream.read(buffer)
                if (read == -1) break
                total += read
                if (total > BackupCodec.MAX_BYTES) {
                    throw BackupCodec.BackupException("That file is too large to be a WhichWatch backup.")
                }
                output.write(buffer, 0, read)
            }
            output.toByteArray().toString(Charsets.UTF_8)
        }
    }

    private fun dataFile(): File = File(context.filesDir, DATA_FILE)

    /** Moves an unreadable library aside so a fresh one can be saved without losing evidence. */
    private fun keepUnreadableFile(file: File): Boolean {
        val backup = File(context.filesDir, "whichwatch-unreadable-${System.currentTimeMillis()}.json")
        return runCatching {
            try {
                Files.move(file.toPath(), backup.toPath(), StandardCopyOption.REPLACE_EXISTING)
            } catch (_: Exception) {
                file.copyTo(backup, overwrite = true)
                file.delete()
            }
        }.isSuccess
    }

    companion object {
        private const val DATA_FILE = "whichwatch-data.json"
    }
}
