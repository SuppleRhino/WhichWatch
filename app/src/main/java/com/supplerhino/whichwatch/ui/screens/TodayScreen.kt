package com.supplerhino.whichwatch.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.supplerhino.whichwatch.data.AppData
import com.supplerhino.whichwatch.data.Watch
import com.supplerhino.whichwatch.data.activeWatches
import com.supplerhino.whichwatch.data.lastWornDate
import com.supplerhino.whichwatch.data.lastWornShort
import com.supplerhino.whichwatch.data.photoFor
import com.supplerhino.whichwatch.data.statusFor
import com.supplerhino.whichwatch.data.todayDateLine
import com.supplerhino.whichwatch.data.wearsOn
import com.supplerhino.whichwatch.ui.components.AppTopBar
import com.supplerhino.whichwatch.ui.components.BrandMark
import com.supplerhino.whichwatch.ui.components.MarkerKeyPanel
import com.supplerhino.whichwatch.ui.components.PrimaryButton
import com.supplerhino.whichwatch.ui.components.TextAction
import com.supplerhino.whichwatch.ui.components.WWPanel
import com.supplerhino.whichwatch.ui.components.WatchTile
import com.supplerhino.whichwatch.ui.theme.WWTheme
import com.supplerhino.whichwatch.ui.theme.WWType
import java.time.LocalDate

/**
 * Today: date line, question, 2-column watch tiles and the bottom action pair
 * ("Log N watches" above "Not today"). Matches the concept boards.
 */
@Composable
fun TodayScreen(
    data: AppData,
    today: LocalDate,
    headline: String,
    onAddWatch: () -> Unit,
    onLog: (LocalDate, Set<String>, String?) -> Unit,
    onSkip: () -> Unit,
    onSettings: () -> Unit,
) {
    val c = WWTheme.colors
    val active = remember(data) {
        data.activeWatches().sortedWith(
            compareBy<Watch> { data.lastWornDate(it.id) == null }
                .thenByDescending { data.lastWornDate(it.id) ?: LocalDate.MIN }
                .thenByDescending { it.dateAdded }
                .thenBy { it.name.lowercase() },
        )
    }
    val loggedIds = remember(data, today) {
        val wornIds = data.wearsOn(today).map { it.watchId }.toSet()
        active.filter { it.id in wornIds }.map { it.id }
    }

    if (active.isEmpty()) {
        TodayEmpty(today = today, headline = headline, onAddWatch = onAddWatch, onSettings = onSettings)
        return
    }

    val selectionSaver = listSaver<List<String>, String>(
        save = { it.toList() },
        restore = { it.toList() },
    )
    var selection by rememberSaveable(today.toString(), stateSaver = selectionSaver) {
        mutableStateOf(loggedIds)
    }
    LaunchedEffect(loggedIds) { selection = loggedIds }

    val selectedSet = selection.toSet()
    val loggedSet = loggedIds.toSet()
    val alreadyLogged = loggedSet.isNotEmpty()
    val unchanged = selectedSet == loggedSet
    val ctaLabel = when {
        selection.isEmpty() -> "Pick a watch"
        alreadyLogged && unchanged -> "Logged today"
        selection.size == 1 -> "Log 1 watch"
        else -> "Log ${selection.size} watches"
    }
    val ctaEnabled = selection.isNotEmpty() && !(alreadyLogged && unchanged)
    val loggedNames = remember(active, loggedSet) { active.filter { it.id in loggedSet }.map { it.name } }

    Column(Modifier.fillMaxSize()) {
        AppTopBar(onSettings = onSettings)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            Text(
                text = todayDateLine(today).uppercase(),
                style = WWType.label,
                color = c.date,
            )
            Column(Modifier.padding(top = 8.dp)) {
                Text(text = headline, style = WWType.display, color = c.ink)
            }
            Column(Modifier.padding(top = 8.dp)) {
                Text(
                    text = if (alreadyLogged) {
                        "Logged today: ${loggedNames.joinToString(", ")}. Tap to change, then log again."
                    } else {
                        "Tap a watch to log it. Pick more than one if you swap later."
                    },
                    style = WWType.body,
                    color = c.body,
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(active, key = { it.id }) { watch ->
                val selected = watch.id in selectedSet
                WatchTile(
                    watch = watch,
                    photo = data.photoFor(watch),
                    status = data.statusFor(watch, today),
                    selected = selected,
                    lastWornShort = lastWornShort(data.lastWornDate(watch.id), today),
                    onToggle = {
                        selection = if (selected) {
                            selectedSet - watch.id
                        } else {
                            selectedSet + watch.id
                        }.toList()
                    },
                )
            }
        }

        // Footer: main CTA first, "Not today" underneath, as on the boards.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 8.dp),
        ) {
            PrimaryButton(
                text = ctaLabel,
                enabled = ctaEnabled,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    onLog(
                        today,
                        selectedSet,
                        if (selection.size == 1) "Logged 1 watch for today." else "Logged ${selection.size} watches for today.",
                    )
                },
            )
            if (!alreadyLogged) {
                TextAction(
                    text = "Not today",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onSkip,
                )
            }
        }
    }
}

@Composable
private fun TodayEmpty(
    today: LocalDate,
    headline: String,
    onAddWatch: () -> Unit,
    onSettings: () -> Unit,
) {
    val c = WWTheme.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        AppTopBar(onSettings = onSettings)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 14.dp, bottom = 24.dp),
        ) {
            Text(
                text = todayDateLine(today).uppercase(),
                style = WWType.label,
                color = c.date,
            )
            Column(Modifier.padding(top = 8.dp)) {
                Text(text = headline, style = WWType.display, color = c.ink)
            }
            Column(Modifier.padding(top = 8.dp)) {
                Text(
                    text = "Tap a watch to log it. Pick more than one if you swap later.",
                    style = WWType.body,
                    color = c.body,
                )
            }
            Column(Modifier.padding(top = 18.dp)) {
                WWPanel(Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        BrandMark(size = 56.dp)
                        Column(Modifier.padding(top = 14.dp)) {
                            Text(
                                text = "Start your watch catalog",
                                style = WWType.heading,
                                color = c.ink,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        Column(Modifier.padding(top = 6.dp)) {
                            Text(
                                text = "Add the watches you own, then log what's on your wrist each day. Everything stays on this phone.",
                                style = WWType.body,
                                color = c.body,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        Column(Modifier.padding(top = 16.dp)) {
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
    }
}
