package com.supplerhino.whichwatch

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.supplerhino.whichwatch.data.AppData
import com.supplerhino.whichwatch.data.BackupCodec
import com.supplerhino.whichwatch.data.CURRENT_SCHEMA_VERSION
import com.supplerhino.whichwatch.data.LocalStore
import com.supplerhino.whichwatch.data.Photo
import com.supplerhino.whichwatch.data.PhotoStore
import com.supplerhino.whichwatch.data.Settings
import com.supplerhino.whichwatch.data.ThemeMode
import com.supplerhino.whichwatch.data.Watch
import com.supplerhino.whichwatch.data.WatchType
import com.supplerhino.whichwatch.data.WearDay
import com.supplerhino.whichwatch.data.activeWatches
import com.supplerhino.whichwatch.data.newId
import com.supplerhino.whichwatch.data.parseIsoDate
import com.supplerhino.whichwatch.data.sanitizeSettings
import com.supplerhino.whichwatch.data.sellThresholdValid
import com.supplerhino.whichwatch.notifications.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.IOException
import java.time.LocalDate

data class BackupPreview(
    val data: AppData,
    val exportedAt: String,
    /** Stored photo file name -> base64 bytes, already validated by BackupCodec. */
    val photos: Map<String, String>,
)

data class WhichWatchUiState(
    val data: AppData = AppData(),
    val isLoading: Boolean = true,
    val pendingImport: BackupPreview? = null,
    val importError: String? = null,
    /** Non-null while a backup is being packed, read or restored; blocks duplicate taps. */
    val busyMessage: String? = null,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app: Application = application
    private val store = LocalStore(application)
    private val photos = PhotoStore(application)
    private val writeMutex = Mutex()

    private val _uiState = MutableStateFlow(WhichWatchUiState())
    val uiState: StateFlow<WhichWatchUiState> = _uiState.asStateFlow()

    /** One-shot snackbar messages. A channel keeps messages queued until the UI is ready. */
    private val _events = Channel<String>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            writeMutex.withLock {
                val loaded = store.load()
                val data = loaded.data
                _uiState.update { it.copy(data = data, isLoading = false) }
                withContext(Dispatchers.IO) {
                    // Tidy orphan photo files left behind by an interrupted save or restore.
                    photos.cleanupExcept(referencedFiles(data))
                    ReminderScheduler.schedule(app, data)
                }
                if (loaded.notice != null) _events.send(loaded.notice)
            }
        }
    }

    // Watches

    /**
     * Adds or updates a watch and its optional cover photo. Photo import, thumbnail
     * generation and persistence run off the main thread; failures leave the library
     * unchanged and are reported through [events].
     */
    fun saveWatch(
        input: Watch,
        newPhotoUri: Uri?,
        removePhoto: Boolean,
        focalX: Float,
        focalY: Float,
        zoom: Float,
    ) {
        if (input.name.isBlank()) return
        if (input.type == WatchType.OTHER && input.customType.isBlank()) return
        viewModelScope.launch {
            writeMutex.withLock {
                val data = _uiState.value.data
                val existing = data.watches.firstOrNull { it.id == input.id }
                val existingPhoto = existing?.coverPhotoId?.let { id ->
                    data.photos.firstOrNull { it.id == id && it.watchId == existing.id }
                }
                val now = System.currentTimeMillis()
                val dateAdded = parseIsoDate(input.dateAdded)?.toString() ?: existing?.dateAdded ?: LocalDate.now().toString()
                val acquired = parseIsoDate(input.acquiredDate)?.toString()
                val safeX = focalX.coerceIn(0f, 1f)
                val safeY = focalY.coerceIn(0f, 1f)
                val safeZoom = zoom.coerceIn(1f, 8f)

                var updatedPhotos = data.photos
                val filesToDelete = ArrayList<String>()
                var photoId: String? = existingPhoto?.id
                var newFiles: List<String> = emptyList()
                var failure: String? = null

                try {
                    when {
                        newPhotoUri != null -> {
                            val id = newId()
                            val original = photos.importOriginal(newPhotoUri, id)
                            val thumb = PhotoStore.thumbnailFileName(id)
                            if (!photos.renderThumbnail(original, thumb, safeX, safeY, safeZoom)) {
                                photos.deleteFiles(listOf(original, thumb))
                                throw IOException("Couldn't read that photo")
                            }
                            newFiles = listOf(original, thumb)
                            val record = Photo(
                                id = id,
                                watchId = input.id,
                                originalName = original,
                                focalX = safeX,
                                focalY = safeY,
                                zoom = safeZoom,
                                thumbnailName = thumb,
                            )
                            updatedPhotos = data.photos.filterNot { it.id == existingPhoto?.id } + record
                            if (existingPhoto != null) {
                                filesToDelete += existingPhoto.originalName
                                filesToDelete += existingPhoto.thumbnailName
                            }
                            photoId = id
                        }
                        existingPhoto != null && removePhoto -> {
                            updatedPhotos = data.photos.filterNot { it.id == existingPhoto.id }
                            filesToDelete += existingPhoto.originalName
                            filesToDelete += existingPhoto.thumbnailName
                            photoId = null
                        }
                        existingPhoto != null -> {
                            val thumb = existingPhoto.thumbnailName.ifBlank { PhotoStore.thumbnailFileName(existingPhoto.id) }
                            val updatedRecord = existingPhoto.copy(
                                focalX = safeX,
                                focalY = safeY,
                                zoom = safeZoom,
                                thumbnailName = thumb,
                            )
                            val thumbnailMissing = photos.fileFor(thumb)?.isFile != true
                            if (updatedRecord != existingPhoto || thumbnailMissing) {
                                if (!photos.renderThumbnail(updatedRecord.originalName, thumb, safeX, safeY, safeZoom)) {
                                    throw IOException("Couldn't read that photo")
                                }
                                if (existingPhoto.thumbnailName.isBlank()) newFiles = listOf(thumb)
                            }
                            if (updatedRecord != existingPhoto) {
                                updatedPhotos = data.photos.map { if (it.id == updatedRecord.id) updatedRecord else it }
                            }
                            if (thumb != existingPhoto.thumbnailName && existingPhoto.thumbnailName.isNotBlank()) {
                                filesToDelete += existingPhoto.thumbnailName
                            }
                            photoId = updatedRecord.id
                        }
                    }
                } catch (_: Exception) {
                    failure = "Couldn't read that photo. Try choosing it again."
                }

                if (failure != null) {
                    withContext(Dispatchers.IO) { photos.deleteFiles(newFiles) }
                    _events.send(failure)
                    return@withLock
                }

                val saved = input.copy(
                    name = input.name.trim(),
                    customType = input.customType.trim(),
                    brand = input.brand.trim(),
                    model = input.model.trim(),
                    nickname = input.nickname.trim(),
                    caliber = input.caliber.trim(),
                    caseSize = input.caseSize.trim(),
                    acquiredDate = acquired,
                    dateAdded = dateAdded,
                    notes = input.notes.trim(),
                    coverPhotoId = photoId,
                    createdAt = existing?.createdAt ?: now,
                    updatedAt = now,
                )
                val watches = if (existing == null) {
                    data.watches + saved
                } else {
                    data.watches.map { if (it.id == saved.id) saved else it }
                }
                val updated = data.copy(
                    schemaVersion = CURRENT_SCHEMA_VERSION,
                    watches = watches,
                    photos = updatedPhotos,
                )
                try {
                    applyData(updated)
                    withContext(Dispatchers.IO) { photos.deleteFiles(filesToDelete) }
                    _events.send(if (existing == null) "Watch added." else "Changes saved.")
                } catch (_: Exception) {
                    withContext(Dispatchers.IO) { photos.deleteFiles(newFiles) }
                    _events.send("Couldn't save your changes. Please try again.")
                }
            }
        }
    }

    fun deleteWatch(watchId: String, deleteHistory: Boolean) {
        viewModelScope.launch {
            writeMutex.withLock {
                val data = _uiState.value.data
                data.watches.firstOrNull { it.id == watchId } ?: return@withLock
                val removedPhotos = data.photos.filter { it.watchId == watchId }
                val updated = if (deleteHistory) {
                    data.copy(
                        watches = data.watches.filterNot { it.id == watchId },
                        photos = data.photos.filterNot { it.watchId == watchId },
                        wearDays = data.wearDays.filterNot { it.watchId == watchId },
                        schemaVersion = CURRENT_SCHEMA_VERSION,
                    )
                } else {
                    val now = System.currentTimeMillis()
                    data.copy(
                        watches = data.watches.map {
                            if (it.id == watchId) it.copy(removed = true, removedAt = now, updatedAt = now) else it
                        },
                        schemaVersion = CURRENT_SCHEMA_VERSION,
                    )
                }
                try {
                    applyData(updated)
                    if (deleteHistory) {
                        withContext(Dispatchers.IO) {
                            photos.deleteFiles(removedPhotos.flatMap { listOf(it.originalName, it.thumbnailName) })
                        }
                    }
                    _events.send(
                        if (deleteHistory) {
                            "Watch deleted."
                        } else {
                            "Watch removed from your collection. Its wear history was kept."
                        },
                    )
                } catch (_: Exception) {
                    _events.send("Couldn't save your changes. Please try again.")
                }
            }
        }
    }

    // Wear logging

    /**
     * Sets which active watches are logged on [date] (Today, backfill or calendar edit).
     * Wear rows for removed watches on that date are preserved so history stays intact.
     */
    fun setDayWears(date: LocalDate, selectedIds: Set<String>, announce: String? = null) {
        viewModelScope.launch {
            writeMutex.withLock {
                val data = _uiState.value.data
                if (date.isAfter(LocalDate.now())) {
                    _events.send("You can't log watches for a future date.")
                    return@withLock
                }
                val iso = date.toString()
                val activeIds = data.activeWatches().map { it.id }.toSet()
                val wanted = selectedIds.filter { it in activeIds }.toSet()
                val kept = data.wearDays.filter { day ->
                    day.date != iso || day.watchId !in activeIds || day.watchId in wanted
                }
                val existing = kept.filter { it.date == iso }.map { it.watchId }.toSet()
                val now = System.currentTimeMillis()
                val added = wanted.filter { it !in existing }.map { WearDay(watchId = it, date = iso, loggedAt = now) }
                val updated = data.copy(wearDays = kept + added, schemaVersion = CURRENT_SCHEMA_VERSION)
                if (updated == data) {
                    announce?.let { _events.send(it) }
                    return@withLock
                }
                try {
                    applyData(updated)
                    announce?.let { _events.send(it) }
                } catch (_: Exception) {
                    _events.send("Couldn't save your changes. Please try again.")
                }
            }
        }
    }

    fun skipToday() {
        val today = LocalDate.now().toString()
        mutate("No reminder today.") { data ->
            data.copy(settings = data.settings.copy(skippedReminderDate = today))
        }
        viewModelScope.launch {
            withContext(Dispatchers.IO) { ReminderScheduler.dismissNotification(app) }
        }
    }

    // Settings

    fun setTheme(mode: ThemeMode) {
        mutate { data -> data.copy(settings = data.settings.copy(theme = mode)) }
    }

    fun saveSettings(settings: Settings, announce: Boolean = true) {
        if (!sellThresholdValid(settings.dustThresholdDays, settings.sellThresholdMonths)) {
            viewModelScope.launch { _events.send("The sell threshold must be later than the dust threshold.") }
            return
        }
        mutate(if (announce) "Settings saved." else null) { data ->
            data.copy(settings = sanitizeSettings(settings))
        }
    }

    fun setReminderEnabled(enabled: Boolean) {
        mutate { data -> data.copy(settings = data.settings.copy(reminderEnabled = enabled)) }
    }

    fun setNotificationTime(minutes: Int) {
        mutate { data -> data.copy(settings = data.settings.copy(notificationMinutes = minutes.coerceIn(0, 1439))) }
    }

    // Backup export and import

    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(busyMessage = "Packing watches and photos…") }
            try {
                val result = writeMutex.withLock {
                    val snapshot = _uiState.value.data
                    val photoData = withContext(Dispatchers.IO) {
                        val map = LinkedHashMap<String, String>()
                        snapshot.photos.forEach { photo ->
                            listOf(photo.originalName, photo.thumbnailName).filter { it.isNotBlank() }.forEach { name ->
                                photos.readBase64(name)?.let { map[name] = it }
                            }
                        }
                        map
                    }
                    val text = withContext(Dispatchers.IO) { BackupCodec.encodeBackup(snapshot, photoData) }
                    store.writeToUri(uri, text)
                    snapshot.watches.size to snapshot.photos.size
                }
                _events.send(
                    "Backup saved: ${result.first} watch${if (result.first == 1) "" else "es"} and ${result.second} photo${if (result.second == 1) "" else "s"}.",
                )
            } catch (_: Exception) {
                _events.send("Couldn't save the backup. Try choosing another location.")
            } finally {
                _uiState.update { it.copy(busyMessage = null) }
            }
        }
    }

    fun prepareImport(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(busyMessage = "Reading backup…") }
            try {
                val envelope = withContext(Dispatchers.IO) {
                    val text = store.readFromUri(uri)
                    BackupCodec.decodeBackup(text)
                }
                _uiState.update {
                    it.copy(
                        pendingImport = BackupPreview(envelope.data, envelope.exportedAt, envelope.photos),
                        importError = null,
                        busyMessage = null,
                    )
                }
            } catch (error: BackupCodec.BackupException) {
                _uiState.update {
                    it.copy(
                        importError = error.message ?: "That backup couldn't be read.",
                        busyMessage = null,
                    )
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        importError = "That file couldn't be opened. Try choosing it again.",
                        busyMessage = null,
                    )
                }
            }
        }
    }

    fun confirmImport() {
        val preview = _uiState.value.pendingImport ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(busyMessage = "Restoring backup…") }
            writeMutex.withLock {
                val previous = _uiState.value.data
                val writtenFiles = ArrayList<String>()
                try {
                    val clean = preview.data.copy(schemaVersion = CURRENT_SCHEMA_VERSION)
                    preview.photos.forEach { (name, base64) ->
                        if (photos.writeBase64(name, base64)) {
                            writtenFiles += name
                        } else {
                            throw IOException("Couldn't write $name")
                        }
                    }
                    applyData(clean)
                    withContext(Dispatchers.IO) {
                        photos.cleanupExcept(referencedFiles(clean))
                    }
                    _uiState.update { it.copy(pendingImport = null, busyMessage = null) }
                    _events.send(
                        "Backup restored: ${clean.watches.size} watch${if (clean.watches.size == 1) "" else "es"} and ${clean.wearDays.size} wear-${if (clean.wearDays.size == 1) "day" else "days"}.",
                    )
                } catch (_: Exception) {
                    // Keep the existing library untouched and remove any files written for the failed restore.
                    runCatching {
                        withContext(Dispatchers.IO) {
                            photos.deleteFiles(writtenFiles)
                            photos.cleanupExcept(referencedFiles(previous))
                        }
                    }
                    _uiState.update {
                        it.copy(
                            pendingImport = null,
                            importError = "The backup is valid, but it couldn't be saved on this device. Nothing was changed.",
                            busyMessage = null,
                        )
                    }
                }
            }
        }
    }

    fun cancelImport() {
        _uiState.update { it.copy(pendingImport = null) }
    }

    fun dismissImportError() {
        _uiState.update { it.copy(importError = null) }
    }

    // Helpers

    /** Saves the library, publishes it to the UI and reschedules the daily reminder. */
    private suspend fun applyData(updated: AppData) {
        store.save(updated)
        _uiState.update { it.copy(data = updated) }
        withContext(Dispatchers.IO) { ReminderScheduler.schedule(app, updated) }
    }

    private fun mutate(successMessage: String? = null, transform: (AppData) -> AppData) {
        viewModelScope.launch {
            writeMutex.withLock {
                val updated = transform(_uiState.value.data).copy(schemaVersion = CURRENT_SCHEMA_VERSION)
                try {
                    applyData(updated)
                    successMessage?.let { _events.send(it) }
                } catch (_: Exception) {
                    _events.send("Couldn't save your changes. Please try again.")
                }
            }
        }
    }

    private fun referencedFiles(data: AppData): Set<String> = data.photos.flatMap { photo ->
        listOf(photo.originalName, photo.thumbnailName)
    }.filter { it.isNotBlank() }.toSet()
}
