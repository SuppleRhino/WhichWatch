package com.supplerhino.whichwatch.data

import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.util.UUID

const val CURRENT_SCHEMA_VERSION = 1

const val DEFAULT_DUST_THRESHOLD_DAYS = 30
const val DEFAULT_SELL_THRESHOLD_MONTHS = 6
const val DEFAULT_NOTIFICATION_MINUTES = 9 * 60

const val MIN_DUST_THRESHOLD_DAYS = 1
const val MAX_DUST_THRESHOLD_DAYS = 365
const val MIN_SELL_THRESHOLD_MONTHS = 1
const val MAX_SELL_THRESHOLD_MONTHS = 120

fun newId(): String = UUID.randomUUID().toString()

@Serializable
enum class WatchType(val label: String) {
    QUARTZ("Quartz"),
    SOLAR("Solar"),
    MANUAL("Manual"),
    AUTOMATIC("Automatic"),
    SPRING_DRIVE("Spring Drive"),
    KINETIC("Kinetic"),
    OTHER("Other"),
}

@Serializable
enum class ThemeMode(val label: String, val storageKey: String) {
    MINT_DIAL("Mint Dial", "mint"),
    DEEP_PETROL("Deep Petrol", "petrol"),
    RALLY_CHRONO("Rally Chrono", "rally"),
    FOLLOW_SYSTEM("Follow system", "system"),
}

/**
 * Bezel status marker: position AND colour both encode the watch's state.
 * The triangle always points at the dial and sits inside the bezel bounds.
 */
enum class WatchStatus(val label: String, val position: String, val rotation: Float) {
    WornRecently("Worn recently", "Top", 0f),
    CollectingDust("Collecting dust", "Left", -90f),
    SellPrompt("Sell prompt", "Bottom", 180f),
    NeverWorn("Never worn", "Right", 90f);

    /** Spoken by TalkBack when a watch bezel is focused. */
    val spoken: String get() = "$position bezel marker: ${label.lowercase()}"

    /** Label used by the marker key. */
    val keyLabel: String get() = "$position · $label".uppercase()

    companion object {
        /** Precedence when a watch qualifies for more than one state. */
        fun resolve(
            neverWorn: Boolean,
            sellPrompt: Boolean,
            collectingDust: Boolean,
            wornRecently: Boolean,
        ): WatchStatus? = when {
            neverWorn -> NeverWorn
            sellPrompt -> SellPrompt
            collectingDust -> CollectingDust
            wornRecently -> WornRecently
            else -> null
        }
    }
}

@Serializable
data class Watch(
    val id: String = newId(),
    val name: String = "",
    val type: WatchType = WatchType.AUTOMATIC,
    /** Free-text type when [type] is [WatchType.OTHER]. */
    val customType: String = "",
    val brand: String = "",
    val model: String = "",
    val nickname: String = "",
    val caliber: String = "",
    val caseSize: String = "",
    /** ISO local date, optional. */
    val acquiredDate: String? = null,
    /** ISO local date. The unworn clock starts here for a never-worn watch. */
    val dateAdded: String = LocalDate.now().toString(),
    val notes: String = "",
    val coverPhotoId: String? = null,
    /** Soft-deleted: hidden from pickers and lists, wear history kept for rankings. */
    val removed: Boolean = false,
    val removedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
) {
    /** Type as shown to the user: free text for "Other", otherwise the enum label. */
    val typeLabel: String
        get() = if (type == WatchType.OTHER && customType.isNotBlank()) customType.trim() else type.label
}

/** One cover photo. The original file is never modified; the thumbnail is derived. */
@Serializable
data class Photo(
    val id: String = newId(),
    val watchId: String = "",
    val originalName: String = "",
    /** Normalised focal point, 0..1 of the oriented image. */
    val focalX: Float = 0.5f,
    val focalY: Float = 0.5f,
    /** 1 = whole short edge fills the square; 4 = 4x magnification. */
    val zoom: Float = 1f,
    val thumbnailName: String = "",
)

/** One watch worn on one local calendar date. Unique on (watchId, date). */
@Serializable
data class WearDay(
    val watchId: String = "",
    val date: String = "",
    val loggedAt: Long = System.currentTimeMillis(),
)

@Serializable
data class Settings(
    /** Minutes after local midnight, 0..1439. Default 9:00 AM. */
    val notificationMinutes: Int = DEFAULT_NOTIFICATION_MINUTES,
    val dustThresholdDays: Int = DEFAULT_DUST_THRESHOLD_DAYS,
    val sellThresholdMonths: Int = DEFAULT_SELL_THRESHOLD_MONTHS,
    val theme: ThemeMode = ThemeMode.MINT_DIAL,
    val reminderEnabled: Boolean = true,
    /** Date the user tapped "Not today"; that day's reminder is suppressed. */
    val skippedReminderDate: String? = null,
)

@Serializable
data class AppData(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val watches: List<Watch> = emptyList(),
    val photos: List<Photo> = emptyList(),
    val wearDays: List<WearDay> = emptyList(),
    val settings: Settings = Settings(),
)

/** Sorted list of type labels in catalog order, used by filters and pickers. */
val WATCH_TYPES: List<WatchType> = WatchType.entries.toList()
