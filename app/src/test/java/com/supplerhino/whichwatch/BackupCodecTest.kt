package com.supplerhino.whichwatch

import com.supplerhino.whichwatch.data.AppData
import com.supplerhino.whichwatch.data.BackupCodec
import com.supplerhino.whichwatch.data.Photo
import com.supplerhino.whichwatch.data.Settings
import com.supplerhino.whichwatch.data.ThemeMode
import com.supplerhino.whichwatch.data.Watch
import com.supplerhino.whichwatch.data.WatchType
import com.supplerhino.whichwatch.data.WearDay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.time.LocalDate
import java.util.Base64

class BackupCodecTest {

    private fun sampleData() = AppData(
        watches = listOf(
            Watch(
                id = "w1",
                name = "Seiko 5 Sports",
                type = WatchType.AUTOMATIC,
                brand = "Seiko",
                model = "SRPD55K1",
                caliber = "4R36",
                caseSize = "42.5 mm",
                acquiredDate = "2024-05-17",
                dateAdded = "2024-05-17",
                notes = "Daily wear",
                coverPhotoId = "p1",
                createdAt = 100L,
                updatedAt = 200L,
            ),
            Watch(
                id = "w2",
                name = "Old Quartz",
                type = WatchType.OTHER,
                customType = "Tuning fork",
                dateAdded = "2023-01-01",
                removed = true,
                removedAt = 300L,
                createdAt = 100L,
                updatedAt = 300L,
            ),
        ),
        photos = listOf(
            Photo(
                id = "p1",
                watchId = "w1",
                originalName = "photo_p1.jpg",
                focalX = 0.4f,
                focalY = 0.6f,
                zoom = 1.5f,
                thumbnailName = "thumb_p1.jpg",
            ),
        ),
        wearDays = listOf(
            WearDay("w1", "2026-12-01", 1L),
            WearDay("w1", "2026-12-02", 2L),
            WearDay("w2", "2025-06-01", 3L),
        ),
        settings = Settings(
            notificationMinutes = 480,
            dustThresholdDays = 45,
            sellThresholdMonths = 9,
            theme = ThemeMode.RALLY_CHRONO,
            reminderEnabled = false,
            skippedReminderDate = "2026-12-27",
        ),
    )

    @Test
    fun storedEncodingRoundTripsEverything() {
        val original = sampleData()
        val text = BackupCodec.encodeStored(original)
        val decoded = BackupCodec.decodeStored(text, availableFiles = setOf("photo_p1.jpg"))
        assertEquals(original, decoded)
    }

    @Test
    fun backupEncodingRoundTripsWithPhotoBytes() {
        val original = sampleData()
        val bytes = byteArrayOf(1, 2, 3, 4, 5)
        val base64 = Base64.getEncoder().encodeToString(bytes)
        val text = BackupCodec.encodeBackup(
            data = original,
            photos = mapOf(
                "photo_p1.jpg" to base64,
                "thumb_p1.jpg" to base64,
                "orphan.jpg" to base64,
            ),
            exportedAt = "2026-12-27T10:00:00Z",
        )
        val envelope = BackupCodec.decodeBackup(text)
        assertEquals("whichwatch", envelope.app)
        assertEquals(1, envelope.formatVersion)
        assertEquals("2026-12-27T10:00:00Z", envelope.exportedAt)
        assertEquals(original, envelope.data)
        assertEquals(setOf("photo_p1.jpg", "thumb_p1.jpg"), envelope.photos.keys)
        assertEquals(base64, envelope.photos["photo_p1.jpg"])
    }

    @Test
    fun backupRejectsBlankWrongAppAndNewerFormats() {
        assertFailsWithMessage("That file is empty.") { BackupCodec.decodeBackup("   ") }

        val good = BackupCodec.encodeBackup(sampleData())
        val wrongApp = good.replace("\"app\": \"whichwatch\"", "\"app\": \"uppercask\"")
        assertFailsWithMessage("That file isn't a WhichWatch backup.") { BackupCodec.decodeBackup(wrongApp) }

        val newer = good.replace("\"formatVersion\": 1", "\"formatVersion\": 99")
        assertFailsWithMessage(
            "This backup was made by a newer version of WhichWatch. Update the app, then try again.",
        ) { BackupCodec.decodeBackup(newer) }

        val older = good.replace("\"formatVersion\": 1", "\"formatVersion\": 0")
        assertFailsWithMessage(
            "This backup was made by an older version of WhichWatch and can't be restored.",
        ) { BackupCodec.decodeBackup(older) }

        val garbage = "{not json"
        assertFailsWithMessage("That file isn't a WhichWatch backup, or it's damaged.") {
            BackupCodec.decodeBackup(garbage)
        }
    }

    @Test
    fun backupRejectsInvalidBase64Photo() {
        val text = BackupCodec.encodeBackup(sampleData(), mapOf("photo_p1.jpg" to "%%%not-base64%%%"))
        assertFailsWithMessage("A photo in this backup is damaged.") { BackupCodec.decodeBackup(text) }
    }

    @Test
    fun sanitizeRejectsDuplicateWatchIds() {
        val data = AppData(
            watches = listOf(
                Watch(id = "dup", name = "One"),
                Watch(id = "dup", name = "Two"),
            ),
        )
        assertFailsWithMessage("This backup contains two watches with the same ID.") {
            BackupCodec.sanitize(data)
        }
    }

    @Test
    fun sanitizeRejectsWearHistoryForUnknownWatch() {
        val data = AppData(
            watches = listOf(Watch(id = "w1", name = "One")),
            wearDays = listOf(WearDay("missing", "2026-12-01")),
        )
        assertFailsWithMessage("This backup has wear history for a watch that isn't in it.") {
            BackupCodec.sanitize(data)
        }
    }

    @Test
    fun sanitizeRejectsInvalidWearDate() {
        val data = AppData(
            watches = listOf(Watch(id = "w1", name = "One")),
            wearDays = listOf(WearDay("w1", "not-a-date")),
        )
        assertFailsWithMessage("This backup has a wear day with an invalid date.") {
            BackupCodec.sanitize(data)
        }
    }

    @Test
    fun sanitizeDeduplicatesWearDaysAndClampsPhotoValues() {
        val data = AppData(
            watches = listOf(
                Watch(id = "w1", name = "One", coverPhotoId = "p1"),
                Watch(id = "w2", name = "Two", coverPhotoId = "p2"),
            ),
            photos = listOf(
                Photo(
                    id = "p1",
                    watchId = "w1",
                    originalName = "photo_p1.jpg",
                    focalX = 9f,
                    focalY = -3f,
                    zoom = 99f,
                    thumbnailName = "thumb_p1.jpg",
                ),
                Photo(
                    id = "p2",
                    watchId = "missing",
                    originalName = "photo_p2.jpg",
                ),
            ),
            wearDays = listOf(
                WearDay("w1", "2026-12-01", 1L),
                WearDay("w1", "2026-12-01", 2L),
                WearDay("w1", "2026-12-02", 3L),
            ),
        )
        val clean = BackupCodec.sanitize(data)
        assertEquals(1, clean.photos.size)
        val photo = clean.photos.first()
        assertEquals(1f, photo.focalX)
        assertEquals(0f, photo.focalY)
        assertEquals(8f, photo.zoom)
        assertEquals("p1", clean.watches.first { it.id == "w1" }.coverPhotoId)
        // Cover photo of w2 pointed at a photo that belonged to a missing watch.
        assertNull(clean.watches.first { it.id == "w2" }.coverPhotoId)
        assertEquals(2, clean.wearDays.size)
        assertEquals(1L, clean.wearDays.first().loggedAt)
    }

    @Test
    fun sanitizeDropsPhotosWhoseOriginalFileIsMissing() {
        val data = AppData(
            watches = listOf(Watch(id = "w1", name = "One", coverPhotoId = "p1")),
            photos = listOf(Photo(id = "p1", watchId = "w1", originalName = "photo_p1.jpg", thumbnailName = "thumb_p1.jpg")),
        )
        val cleanMissing = BackupCodec.sanitize(data, availableFiles = setOf("thumb_p1.jpg"))
        assertTrue(cleanMissing.photos.isEmpty())
        assertNull(cleanMissing.watches.first().coverPhotoId)

        val cleanPresent = BackupCodec.sanitize(data, availableFiles = setOf("photo_p1.jpg"))
        assertEquals(1, cleanPresent.photos.size)
        assertEquals("p1", cleanPresent.watches.first().coverPhotoId)
    }

    @Test
    fun sanitizeKeepsRemovedWatchAndItsHistory() {
        val data = AppData(
            watches = listOf(Watch(id = "w1", name = "One", removed = true, removedAt = 50L)),
            wearDays = listOf(WearDay("w1", "2026-01-01", 1L)),
        )
        val clean = BackupCodec.sanitize(data)
        assertTrue(clean.watches.single().removed)
        assertEquals(50L, clean.watches.single().removedAt)
        assertEquals(1, clean.wearDays.size)
    }

    @Test
    fun storedEncodingRejectsNewerSchema() {
        val text = BackupCodec.encodeStored(sampleData())
            .replace(Regex("\"schemaVersion\"\\s*:\\s*1"), "\"schemaVersion\": 99")
        assertFailsWithMessage(
            "This data was made by a newer version of WhichWatch. Update the app, then try again.",
        ) { BackupCodec.decodeStored(text) }
    }

    @Test
    fun sanitizeClampsSettings() {
        val data = AppData(
            watches = listOf(Watch(id = "w1", name = "One")),
            settings = Settings(dustThresholdDays = 30, sellThresholdMonths = 1),
        )
        val clean = BackupCodec.sanitize(data)
        assertEquals(2, clean.settings.sellThresholdMonths)
        assertEquals(LocalDate.now().toString(), Watch().dateAdded)
        assertFalse(clean.watches.isEmpty())
    }

    private fun assertFailsWithMessage(expected: String, block: () -> Unit) {
        try {
            block()
            fail("Expected BackupException with message: $expected")
        } catch (error: BackupCodec.BackupException) {
            assertEquals(expected, error.message)
        }
    }
}
