package com.supplerhino.whichwatch.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.time.Instant
import java.time.LocalDate
import java.util.Base64

@Serializable
data class BackupEnvelope(
    val app: String = BackupCodec.APP_ID,
    val formatVersion: Int = BackupCodec.FORMAT_VERSION,
    val exportedAt: String = Instant.now().toString(),
    val data: AppData = AppData(),
    /** Stored photo file name -> base64-encoded original or thumbnail bytes. */
    val photos: Map<String, String> = emptyMap(),
)

/**
 * Serializes, parses and validates WhichWatch data.
 *
 * A backup is a JSON envelope holding the library plus every referenced photo file
 * (base64, keyed by its private file name). No Android types here so the import rules
 * are tested on the JVM.
 */
object BackupCodec {

    const val APP_ID = "whichwatch"
    const val FORMAT_ID = "com.supplerhino.whichwatch.backup"
    const val FORMAT_VERSION = 1
    const val MIME_TYPE = "application/json"
    const val MAX_BYTES = 96 * 1024 * 1024
    const val MAX_PHOTO_BYTES = 8 * 1024 * 1024

    private const val MAX_WATCHES = 10_000
    private const val MAX_WEAR_DAYS = 1_000_000
    private const val MAX_NAME = 120
    private const val MAX_SHORT_TEXT = 120
    private const val MAX_NOTES = 20_000
    private const val MAX_CASING = 30
    private const val MAX_CUSTOM_TYPE = 60
    private const val MAX_CASE_SIZE = 40
    private const val MAX_ZOOM = 8f

    private val ID_PATTERN = Regex("^[A-Za-z0-9_-]{1,64}$")
    private val PHOTO_NAME_PATTERN = Regex("^[A-Za-z0-9_-]{1,80}\\.(jpg|jpeg|png|webp)$")

    class BackupException(message: String) : Exception(message)

    private val backupJson = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
        isLenient = false
    }

    private val storedJson = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        isLenient = false
    }

    fun defaultFileName(date: LocalDate = LocalDate.now()): String = "whichwatch-backup-$date.wwbak.json"

    fun encodeBackup(
        data: AppData,
        photos: Map<String, String> = emptyMap(),
        exportedAt: String = Instant.now().toString(),
    ): String {
        val envelope = BackupEnvelope(
            exportedAt = exportedAt,
            data = data.copy(schemaVersion = CURRENT_SCHEMA_VERSION),
            photos = photos,
        )
        return backupJson.encodeToString(BackupEnvelope.serializer(), envelope)
    }

    /** Parses and validates a backup file. Throws [BackupException] with a user-facing message. */
    fun decodeBackup(text: String): BackupEnvelope {
        if (text.isBlank()) throw BackupException("That file is empty.")
        val envelope = try {
            backupJson.decodeFromString(BackupEnvelope.serializer(), text)
        } catch (_: Exception) {
            throw BackupException("That file isn't a WhichWatch backup, or it's damaged.")
        }
        if (envelope.app != APP_ID) {
            throw BackupException("That file isn't a WhichWatch backup.")
        }
        if (envelope.formatVersion > FORMAT_VERSION) {
            throw BackupException("This backup was made by a newer version of WhichWatch. Update the app, then try again.")
        }
        if (envelope.formatVersion < FORMAT_VERSION) {
            throw BackupException("This backup was made by an older version of WhichWatch and can't be restored.")
        }

        val validatedPhotos = LinkedHashMap<String, String>()
        envelope.photos.forEach { (rawName, rawBase64) ->
            val name = rawName.trim()
            if (!PHOTO_NAME_PATTERN.matches(name)) {
                throw BackupException("This backup contains an invalid photo reference.")
            }
            val bytes = try {
                Base64.getDecoder().decode(rawBase64)
            } catch (_: Exception) {
                throw BackupException("A photo in this backup is damaged.")
            }
            if (bytes.isEmpty() || bytes.size > MAX_PHOTO_BYTES) {
                throw BackupException("A photo in this backup is damaged.")
            }
            validatedPhotos[name] = rawBase64
        }

        val clean = sanitize(envelope.data, availableFiles = validatedPhotos.keys)

        // Only keep photo files that a surviving photo record actually points at.
        val usedPhotos = LinkedHashMap<String, String>()
        clean.photos.forEach { photo ->
            validatedPhotos[photo.originalName]?.let { usedPhotos[photo.originalName] = it }
            validatedPhotos[photo.thumbnailName]?.let { usedPhotos[photo.thumbnailName] = it }
        }

        return envelope.copy(
            formatVersion = FORMAT_VERSION,
            data = clean,
            photos = usedPhotos,
        )
    }

    fun encodeStored(data: AppData): String =
        storedJson.encodeToString(AppData.serializer(), data.copy(schemaVersion = CURRENT_SCHEMA_VERSION))

    /**
     * Parses the app's private data file. When [availableFiles] is provided, photo records
     * whose original file is missing are dropped so the UI never points at nothing.
     */
    fun decodeStored(text: String, availableFiles: Set<String>? = null): AppData {
        if (text.isBlank()) throw BackupException("The saved file is empty.")
        val data = try {
            storedJson.decodeFromString(AppData.serializer(), text)
        } catch (_: Exception) {
            throw BackupException("The saved file isn't valid WhichWatch data.")
        }
        return sanitize(data, availableFiles)
    }

    /**
     * Checks limits and repairs cosmetic issues (whitespace, clamped focal points,
     * duplicate wear-days) without silently dropping watches. Structural problems fail loudly.
     */
    fun sanitize(data: AppData, availableFiles: Set<String>? = null): AppData {
        if (data.schemaVersion > CURRENT_SCHEMA_VERSION) {
            throw BackupException("This data was made by a newer version of WhichWatch. Update the app, then try again.")
        }
        // Migration hook: older schema versions get upgraded here once schema 2 exists.
        if (data.schemaVersion < CURRENT_SCHEMA_VERSION) {
            throw BackupException("This data uses an older WhichWatch format that can't be restored.")
        }
        if (data.watches.size > MAX_WATCHES) throw BackupException("This backup has too many watches.")
        if (data.wearDays.size > MAX_WEAR_DAYS) throw BackupException("This backup has too much wear history.")

        val now = System.currentTimeMillis()
        val watchIds = HashSet<String>()
        val watches = data.watches.map { raw ->
            val id = raw.id.trim()
            if (!ID_PATTERN.matches(id)) throw BackupException("This backup contains an invalid watch ID.")
            if (!watchIds.add(id)) throw BackupException("This backup contains two watches with the same ID.")
            val name = raw.name.trim()
            if (name.isEmpty()) throw BackupException("Every watch in a backup needs a name.")
            if (name.length > MAX_NAME) throw BackupException("A watch name in this backup is too long.")
            val dateAdded = parseIsoDate(raw.dateAdded) ?: LocalDate.now()
            val acquired = parseIsoDate(raw.acquiredDate)
            val removed = raw.removed || raw.removedAt != null
            raw.copy(
                id = id,
                name = name,
                customType = raw.customType.trim().take(MAX_CUSTOM_TYPE),
                brand = raw.brand.trim().take(MAX_SHORT_TEXT),
                model = raw.model.trim().take(MAX_SHORT_TEXT),
                nickname = raw.nickname.trim().take(MAX_SHORT_TEXT),
                caliber = raw.caliber.trim().take(MAX_SHORT_TEXT),
                caseSize = raw.caseSize.trim().take(MAX_CASE_SIZE),
                acquiredDate = acquired?.toString(),
                dateAdded = dateAdded.toString(),
                notes = raw.notes.trim().take(MAX_NOTES),
                removed = removed,
                removedAt = if (removed) (raw.removedAt ?: now) else null,
                createdAt = if (raw.createdAt > 0) raw.createdAt else now,
                updatedAt = if (raw.updatedAt > 0) raw.updatedAt else now,
            )
        }

        val photoIds = HashSet<String>()
        val photos = data.photos.mapNotNull { raw ->
            val id = raw.id.trim()
            if (!ID_PATTERN.matches(id)) throw BackupException("This backup contains an invalid photo ID.")
            if (!photoIds.add(id)) throw BackupException("This backup contains two photos with the same ID.")
            if (raw.watchId !in watchIds) return@mapNotNull null
            val originalName = raw.originalName.trim()
            val thumbnailName = raw.thumbnailName.trim()
            if (!PHOTO_NAME_PATTERN.matches(originalName)) return@mapNotNull null
            if (availableFiles != null && originalName !in availableFiles) return@mapNotNull null
            raw.copy(
                id = id,
                originalName = originalName,
                thumbnailName = if (PHOTO_NAME_PATTERN.matches(thumbnailName)) thumbnailName else "",
                focalX = if (raw.focalX.isFinite()) raw.focalX.coerceIn(0f, 1f) else 0.5f,
                focalY = if (raw.focalY.isFinite()) raw.focalY.coerceIn(0f, 1f) else 0.5f,
                zoom = if (raw.zoom.isFinite()) raw.zoom.coerceIn(1f, MAX_ZOOM) else 1f,
            )
        }
        val photoById = photos.associateBy { it.id }
        val cleanedWatches = watches.map { watch ->
            val cover = watch.coverPhotoId?.let { photoById[it] }
            if (cover != null && cover.watchId == watch.id) watch else watch.copy(coverPhotoId = null)
        }

        val seenWearKeys = HashSet<String>()
        val wearDays = data.wearDays.mapNotNull { raw ->
            if (raw.watchId !in watchIds) {
                throw BackupException("This backup has wear history for a watch that isn't in it.")
            }
            val date = parseIsoDate(raw.date) ?: throw BackupException("This backup has a wear day with an invalid date.")
            val key = raw.watchId + "|" + date
            if (!seenWearKeys.add(key)) return@mapNotNull null
            raw.copy(date = date.toString(), loggedAt = if (raw.loggedAt > 0) raw.loggedAt else now)
        }

        return AppData(
            schemaVersion = CURRENT_SCHEMA_VERSION,
            watches = cleanedWatches,
            photos = photos,
            wearDays = wearDays,
            settings = sanitizeSettings(data.settings),
        )
    }
}
