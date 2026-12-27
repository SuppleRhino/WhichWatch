package com.supplerhino.whichwatch

import com.supplerhino.whichwatch.data.AppData
import com.supplerhino.whichwatch.data.ThemeMode
import com.supplerhino.whichwatch.data.Watch
import com.supplerhino.whichwatch.data.WatchStatus
import com.supplerhino.whichwatch.data.WatchType
import com.supplerhino.whichwatch.data.WearDay
import com.supplerhino.whichwatch.ui.screens.CollectionSort
import com.supplerhino.whichwatch.ui.screens.filterWatches
import com.supplerhino.whichwatch.ui.screens.sortWatches
import com.supplerhino.whichwatch.ui.theme.AppTheme
import com.supplerhino.whichwatch.ui.theme.resolveAppTheme
import org.junit.Assert.assertEquals
import org.junit.Test

class CatalogTest {

    private val watches = listOf(
        Watch(id = "seiko", name = "Seiko 5 Sports", type = WatchType.AUTOMATIC, brand = "Seiko", model = "SRPD55K1", dateAdded = "2024-05-17"),
        Watch(id = "prx", name = "Tissot PRX", type = WatchType.QUARTZ, brand = "Tissot", nickname = "Office watch", dateAdded = "2026-06-01"),
        Watch(id = "snowflake", name = "Grand Seiko Snowflake", type = WatchType.SPRING_DRIVE, brand = "Grand Seiko", dateAdded = "2025-01-10"),
        Watch(id = "junghans", name = "Junghans Max Bill", type = WatchType.OTHER, customType = "Mechanical", brand = "Junghans", dateAdded = "2023-12-01"),
    )
    private val data = AppData(
        watches = watches,
        wearDays = listOf(
            WearDay("seiko", "2026-12-20"),
            WearDay("seiko", "2026-12-21"),
            WearDay("seiko", "2026-12-22"),
            WearDay("snowflake", "2026-12-25"),
            WearDay("prx", "2026-12-10"),
            WearDay("prx", "2026-12-11"),
        ),
    )

    @Test
    fun searchMatchesNameBrandModelNicknameAndType() {
        assertEquals(listOf("seiko", "snowflake"), filterWatches(watches, "seiko", null).map { it.id })
        assertEquals(listOf("seiko"), filterWatches(watches, "srpd", null).map { it.id })
        assertEquals(listOf("prx"), filterWatches(watches, "office", null).map { it.id })
        assertEquals(listOf("junghans"), filterWatches(watches, "mechanical", null).map { it.id })
        assertEquals(0, filterWatches(watches, "nomatch", null).size)
    }

    @Test
    fun filterByTypeCombinesWithSearch() {
        assertEquals(listOf("seiko"), filterWatches(watches, "", WatchType.AUTOMATIC).map { it.id })
        assertEquals(listOf("seiko"), filterWatches(watches, "seiko", WatchType.AUTOMATIC).map { it.id })
        assertEquals(listOf("snowflake"), filterWatches(watches, "seiko", WatchType.SPRING_DRIVE).map { it.id })
        assertEquals(0, filterWatches(watches, "tissot", WatchType.AUTOMATIC).size)
    }

    @Test
    fun sortRecentlyWornPutsNeverWornLast() {
        val sorted = sortWatches(data, watches, CollectionSort.RecentlyWorn)
        assertEquals(listOf("snowflake", "seiko", "prx", "junghans"), sorted.map { it.id })
    }

    @Test
    fun sortMostWornUsesWearDayCount() {
        val sorted = sortWatches(data, watches, CollectionSort.MostWorn)
        assertEquals(listOf("seiko", "prx", "snowflake", "junghans"), sorted.map { it.id })
    }

    @Test
    fun sortByNameAndDateAdded() {
        assertEquals(
            listOf("snowflake", "junghans", "seiko", "prx"),
            sortWatches(data, watches, CollectionSort.Name).map { it.id },
        )
        assertEquals(
            listOf("prx", "snowflake", "seiko", "junghans"),
            sortWatches(data, watches, CollectionSort.DateAdded).map { it.id },
        )
    }

    @Test
    fun followSystemThemeMapsLightToMintAndDarkToPetrol() {
        assertEquals(AppTheme.MintDial, resolveAppTheme(ThemeMode.FOLLOW_SYSTEM, systemDark = false))
        assertEquals(AppTheme.DeepPetrol, resolveAppTheme(ThemeMode.FOLLOW_SYSTEM, systemDark = true))
        assertEquals(AppTheme.RallyChrono, resolveAppTheme(ThemeMode.RALLY_CHRONO, systemDark = true))
        assertEquals(AppTheme.MintDial, resolveAppTheme(ThemeMode.MINT_DIAL, systemDark = true))
        assertEquals(AppTheme.DeepPetrol, resolveAppTheme(ThemeMode.DEEP_PETROL, systemDark = false))
    }

    @Test
    fun statusSpokenLabelsNamePositionAndState() {
        assertEquals("Top bezel marker: worn recently", WatchStatus.WornRecently.spoken)
        assertEquals("Left bezel marker: collecting dust", WatchStatus.CollectingDust.spoken)
        assertEquals("Bottom bezel marker: sell prompt", WatchStatus.SellPrompt.spoken)
        assertEquals("Right bezel marker: never worn", WatchStatus.NeverWorn.spoken)
    }
}
