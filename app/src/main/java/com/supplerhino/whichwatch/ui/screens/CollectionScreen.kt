package com.supplerhino.whichwatch.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.supplerhino.whichwatch.data.AppData
import com.supplerhino.whichwatch.data.Watch
import com.supplerhino.whichwatch.data.WatchType
import com.supplerhino.whichwatch.data.activeWatches
import com.supplerhino.whichwatch.data.lastWornDate
import com.supplerhino.whichwatch.data.lastWornShort
import com.supplerhino.whichwatch.data.photoFor
import com.supplerhino.whichwatch.data.statusFor
import com.supplerhino.whichwatch.data.totalWearDays
import com.supplerhino.whichwatch.ui.components.AppTopBar
import com.supplerhino.whichwatch.ui.components.MarkerKeyPanel
import com.supplerhino.whichwatch.ui.components.PrimaryButton
import com.supplerhino.whichwatch.ui.components.TextAction
import com.supplerhino.whichwatch.ui.components.WWChip
import com.supplerhino.whichwatch.ui.components.WWPanel
import com.supplerhino.whichwatch.ui.components.WatchCard
import com.supplerhino.whichwatch.ui.theme.WWTheme
import com.supplerhino.whichwatch.ui.theme.WWType
import java.time.LocalDate

/** Filter chips in the order shown on the concept boards. */
private val COLLECTION_TYPE_ORDER = listOf(
    WatchType.AUTOMATIC,
    WatchType.MANUAL,
    WatchType.SPRING_DRIVE,
    WatchType.QUARTZ,
    WatchType.SOLAR,
    WatchType.KINETIC,
    WatchType.OTHER,
)

enum class CollectionSort(val label: String) {
    RecentlyWorn("Recently worn"),
    MostWorn("Most worn"),
    Name("Name"),
    DateAdded("Date added"),
}

fun sortWatches(data: AppData, watches: List<Watch>, sort: CollectionSort): List<Watch> = when (sort) {
    CollectionSort.RecentlyWorn -> watches.sortedWith(
        compareBy<Watch> { data.lastWornDate(it.id) == null }
            .thenByDescending { data.lastWornDate(it.id) ?: LocalDate.MIN }
            .thenByDescending { it.dateAdded }
            .thenBy { it.name.lowercase() },
    )
    CollectionSort.MostWorn -> watches.sortedWith(
        compareByDescending<Watch> { data.totalWearDays(it.id) }
            .thenBy { it.name.lowercase() },
    )
    CollectionSort.Name -> watches.sortedWith(compareBy<Watch> { it.name.lowercase() }.thenBy { it.id })
    CollectionSort.DateAdded -> watches.sortedWith(
        compareByDescending<Watch> { it.dateAdded }
            .thenBy { it.name.lowercase() },
    )
}

fun filterWatches(watches: List<Watch>, query: String, type: WatchType?): List<Watch> {
    val q = query.trim().lowercase()
    return watches.filter { watch ->
        val typeMatches = type == null || watch.type == type
        val searchMatches = q.isEmpty() ||
            watch.name.lowercase().contains(q) ||
            watch.brand.lowercase().contains(q) ||
            watch.model.lowercase().contains(q) ||
            watch.nickname.lowercase().contains(q) ||
            watch.typeLabel.lowercase().contains(q)
        typeMatches && searchMatches
    }
}

/**
 * Collection: catalog header with "+ Add watch" on the right, search, wrapping
 * filter chips and a 2-column card grid. Empty and no-match states included.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CollectionScreen(
    data: AppData,
    today: LocalDate,
    onAddWatch: () -> Unit,
    onOpenWatch: (String) -> Unit,
    onSettings: () -> Unit,
) {
    val c = WWTheme.colors
    val active = remember(data) { data.activeWatches() }
    var query by rememberSaveable { mutableStateOf("") }
    var selectedTypeName by rememberSaveable { mutableStateOf<String?>(null) }
    var sortName by rememberSaveable { mutableStateOf(CollectionSort.RecentlyWorn.name) }
    var sortMenuOpen by remember { mutableStateOf(false) }
    val selectedType = selectedTypeName?.let { name -> WatchType.entries.firstOrNull { it.name == name } }
    val sort = CollectionSort.entries.firstOrNull { it.name == sortName } ?: CollectionSort.RecentlyWorn
    val filtered = remember(active, query, selectedType, sort) {
        sortWatches(data, filterWatches(active, query, selectedType), sort)
    }

    Column(Modifier.fillMaxSize()) {
        AppTopBar(onSettings = onSettings)

        if (active.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
            ) {
                Text("Collection", style = WWType.display, color = c.ink)
                Column(Modifier.padding(top = 4.dp)) {
                    Text("0 WATCHES IN YOUR CATALOG", style = WWType.label, color = c.meta)
                }
                Column(Modifier.padding(top = 16.dp)) {
                    WWPanel(Modifier.fillMaxWidth()) {
                        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Start your watch catalog",
                                style = WWType.heading,
                                color = c.ink,
                                textAlign = TextAlign.Center,
                            )
                            Column(Modifier.padding(top = 6.dp)) {
                                Text(
                                    text = "Add the watches you own to see them here as a catalog you can search and sort.",
                                    style = WWType.body,
                                    color = c.body,
                                    textAlign = TextAlign.Center,
                                )
                            }
                            Column(Modifier.padding(top = 14.dp)) {
                                PrimaryButton(
                                    text = "+ Add your first watch",
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = onAddWatch,
                                )
                            }
                        }
                    }
                }
                Column(Modifier.padding(top = 14.dp)) {
                    MarkerKeyPanel()
                }
            }
            return@Column
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Header: title + count on the left, "+ Add watch" on the right.
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Collection", style = WWType.display, color = c.ink)
                        Text(
                            "${active.size} ${if (active.size == 1) "WATCH" else "WATCHES"} IN YOUR CATALOG",
                            style = WWType.label,
                            color = c.meta,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    PrimaryButton(
                        text = "+ Add watch",
                        minHeight = 44.dp,
                        onClick = onAddWatch,
                    )
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search your catalog", style = WWType.body, color = c.meta) },
                    textStyle = WWType.body,
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = c.meta,
                        )
                    },
                    trailingIcon = if (query.isNotEmpty()) {
                        { TextAction(text = "Clear", onClick = { query = "" }) }
                    } else {
                        null
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = c.ink,
                        unfocusedTextColor = c.ink,
                        cursorColor = c.link,
                        focusedBorderColor = c.ink,
                        unfocusedBorderColor = c.cardEdge,
                        focusedContainerColor = c.panel,
                        unfocusedContainerColor = c.panel,
                        focusedPlaceholderColor = c.meta,
                        unfocusedPlaceholderColor = c.meta,
                        focusedLeadingIconColor = c.meta,
                        unfocusedLeadingIconColor = c.meta,
                    ),
                )
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    WWChip(
                        text = "All ${active.size}",
                        selected = selectedType == null,
                        onClick = { selectedTypeName = null },
                    )
                    COLLECTION_TYPE_ORDER.forEach { type ->
                        WWChip(
                            text = type.label,
                            selected = selectedType == type,
                            onClick = { selectedTypeName = type.name },
                        )
                    }
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "${filtered.size} shown",
                        style = WWType.labelSmall,
                        color = c.meta,
                    )
                    Box {
                        TextAction(
                            text = "Sort: ${sort.label} ▾",
                            color = c.link,
                            onClick = { sortMenuOpen = true },
                        )
                        DropdownMenu(
                            expanded = sortMenuOpen,
                            onDismissRequest = { sortMenuOpen = false },
                            containerColor = c.panel,
                        ) {
                            CollectionSort.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = option.label,
                                            style = WWType.body,
                                            color = if (option == sort) c.link else c.ink,
                                        )
                                    },
                                    onClick = {
                                        sortName = option.name
                                        sortMenuOpen = false
                                    },
                                )
                            }
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    WWPanel(Modifier.fillMaxWidth()) {
                        Text("No watches match", style = WWType.heading, color = c.ink)
                        Text(
                            text = "Try a different search or clear the filters.",
                            style = WWType.body,
                            color = c.body,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                        TextAction(
                            text = "Clear filters",
                            onClick = {
                                query = ""
                                selectedTypeName = null
                            },
                        )
                    }
                }
            } else {
                items(filtered, key = { it.id }) { watch ->
                    WatchCard(
                        watch = watch,
                        photo = data.photoFor(watch),
                        status = data.statusFor(watch, today),
                        lastWornShort = lastWornShort(data.lastWornDate(watch.id), today),
                        onClick = { onOpenWatch(watch.id) },
                    )
                }
            }
        }
    }
}
