package com.supplerhino.whichwatch.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.supplerhino.whichwatch.data.AppData
import com.supplerhino.whichwatch.data.activeWatches
import com.supplerhino.whichwatch.data.formatLongDate
import com.supplerhino.whichwatch.data.monthCells
import com.supplerhino.whichwatch.data.parseIsoDate
import com.supplerhino.whichwatch.data.photoFor
import com.supplerhino.whichwatch.data.statusFor
import com.supplerhino.whichwatch.ui.components.AppTopBar
import com.supplerhino.whichwatch.ui.components.WWIconButton
import com.supplerhino.whichwatch.ui.components.WatchFace
import com.supplerhino.whichwatch.ui.theme.WWTheme
import com.supplerhino.whichwatch.ui.theme.WWType
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Calendar history: a Monday-first month grid with a dot on every day that has
 * at least one wear logged. Tapping a day opens the same multi-select picker
 * used on Today so a day can be changed or backfilled.
 */
@Composable
fun CalendarScreen(
    data: AppData,
    today: LocalDate,
    onSettings: () -> Unit,
    onSetDay: (LocalDate, Set<String>) -> Unit,
) {
    val c = WWTheme.colors
    val context = LocalContext.current
    val currentMonth = remember(today) { YearMonth.from(today) }
    var monthIso by rememberSaveable { mutableStateOf(currentMonth.toString()) }
    val month = remember(monthIso) { runCatching { YearMonth.parse(monthIso) }.getOrDefault(currentMonth) }
    var openDayIso by rememberSaveable { mutableStateOf<String?>(null) }
    val cells = remember(month) { monthCells(month) }
    val monthLabel = remember(month) {
        month.atDay(1).format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.UK))
    }
    val wearsByDate = remember(data.wearDays) { data.wearDays.groupingBy { it.date }.eachCount() }

    Column(Modifier.fillMaxSize()) {
        AppTopBar(onSettings = onSettings)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 12.dp, bottom = 28.dp),
        ) {
            Text("Calendar", style = WWType.display, color = c.ink)
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Tap a day to add or remove watches for that day.",
                style = WWType.body,
                color = c.body,
            )

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                WWIconButton(
                    description = "Previous month",
                    onClick = { monthIso = month.minusMonths(1).toString() },
                ) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = null, tint = c.ink)
                }
                Text(
                    text = monthLabel.uppercase(Locale.UK),
                    style = WWType.label,
                    color = c.ink,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
                WWIconButton(
                    description = "Next month",
                    enabled = month.isBefore(currentMonth),
                    onClick = { monthIso = month.plusMonths(1).toString() },
                ) {
                    Icon(
                        Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = if (month.isBefore(currentMonth)) c.ink else c.meta.copy(alpha = 0.4f),
                    )
                }
            }

            Spacer(Modifier.height(4.dp))
            Row(Modifier.fillMaxWidth()) {
                listOf("M", "T", "W", "T", "F", "S", "S").forEach { letter ->
                    Text(
                        text = letter,
                        style = WWType.labelSmall,
                        color = c.meta,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(Modifier.height(4.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(c.panel, RoundedCornerShape(14.dp))
                    .border(1.dp, c.cardEdge, RoundedCornerShape(14.dp))
                    .padding(4.dp),
            ) {
                cells.chunked(7).forEach { week ->
                    Row(Modifier.fillMaxWidth()) {
                        week.forEach { date ->
                            if (date == null) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 52.dp),
                                )
                            } else {
                                DayCell(
                                    date = date,
                                    today = today,
                                    count = wearsByDate[date.toString()] ?: 0,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 52.dp),
                                    onClick = {
                                        if (date.isAfter(today)) {
                                            Toast.makeText(
                                                context,
                                                "You can't log watches for a future date.",
                                                Toast.LENGTH_SHORT,
                                            ).show()
                                        } else {
                                            openDayIso = date.toString()
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    Modifier
                        .size(8.dp)
                        .background(c.ink, CircleShape),
                )
                Text(
                    text = "A dot means at least one watch was logged that day.",
                    style = WWType.labelSmall,
                    color = c.meta,
                )
            }
        }
    }

    val openDay = parseIsoDate(openDayIso)
    if (openDay != null) {
        DayEditorDialog(
            date = openDay,
            today = today,
            data = data,
            onDismiss = { openDayIso = null },
            onSave = { selected ->
                onSetDay(openDay, selected)
                openDayIso = null
            },
        )
    }
}

@Composable
private fun DayCell(
    date: LocalDate,
    today: LocalDate,
    count: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val c = WWTheme.colors
    val isToday = date == today
    val future = date.isAfter(today)
    val shape = RoundedCornerShape(10.dp)
    val bg = when {
        isToday -> c.ctaBg
        count > 0 -> c.control
        else -> c.panel
    }
    val ink = when {
        isToday -> c.ctaText
        future -> c.meta.copy(alpha = 0.5f)
        else -> c.ink
    }
    val description = when {
        future -> "${formatLongDate(date)}, future date"
        count == 0 -> "${formatLongDate(date)}, nothing logged"
        count == 1 -> "${formatLongDate(date)}, 1 wear logged"
        else -> "${formatLongDate(date)}, $count wears logged"
    }
    Column(
        modifier = modifier
            .background(bg, shape)
            .border(1.dp, if (isToday) c.ctaBg else c.cardEdge.copy(alpha = if (future) 0.5f else 1f), shape)
            .clickable(role = Role.Button, onClickLabel = "Edit this day", onClick = onClick)
            .semantics { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            style = WWType.title,
            color = ink,
        )
        if (count > 0) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(count.coerceAtMost(3)) {
                    Box(
                        Modifier
                            .size(5.dp)
                            .background(if (isToday) c.ctaText else c.ink, CircleShape),
                    )
                }
            }
        }
    }
}

@Composable
private fun DayEditorDialog(
    date: LocalDate,
    today: LocalDate,
    data: AppData,
    onDismiss: () -> Unit,
    onSave: (Set<String>) -> Unit,
) {
    val c = WWTheme.colors
    val iso = date.toString()
    val active = remember(data.watches) {
        data.activeWatches().sortedWith(compareBy { it.name.lowercase() })
    }
    val initialSelected = remember(iso, data.wearDays, active) {
        val activeIds = active.map { it.id }.toSet()
        data.wearDays.filter { it.date == iso && it.watchId in activeIds }.map { it.watchId }.toSet()
    }
    var selected by remember(iso) { mutableStateOf(initialSelected) }
    val removedNames = remember(iso, data.watches, data.wearDays) {
        val wornIds = data.wearDays.filter { it.date == iso }.map { it.watchId }.toSet()
        data.watches.filter { it.removed && it.id in wornIds }.map { it.name }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.panel,
        titleContentColor = c.ink,
        textContentColor = c.body,
        title = { Text(formatLongDate(date), style = WWType.heading, color = c.ink) },
        text = {
            Column {
                if (active.isEmpty()) {
                    Text(
                        text = "Add a watch first, then you can log it here.",
                        style = WWType.body,
                        color = c.body,
                    )
                } else {
                    Text(
                        text = "Pick the watches you wore on this day.",
                        style = WWType.bodySmall,
                        color = c.body,
                    )
                    Spacer(Modifier.height(6.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 340.dp)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        active.forEach { watch ->
                            val checked = watch.id in selected
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .toggleable(
                                        value = checked,
                                        role = Role.Checkbox,
                                        onValueChange = { on ->
                                            selected = if (on) selected + watch.id else selected - watch.id
                                        },
                                    )
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = null,
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = c.ctaBg,
                                        uncheckedColor = c.ink,
                                        checkmarkColor = c.ctaText,
                                    ),
                                )
                                Spacer(Modifier.width(6.dp))
                                WatchFace(
                                    watch = watch,
                                    photo = data.photoFor(watch),
                                    status = data.statusFor(watch, today),
                                    size = 32.dp,
                                    compact = true,
                                )
                                Spacer(Modifier.width(8.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(watch.name, style = WWType.title, color = c.ink)
                                    Text(watch.typeLabel.uppercase(), style = WWType.labelSmall, color = c.meta)
                                }
                            }
                        }
                    }
                }
                if (removedNames.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Kept history: ${removedNames.joinToString(", ")} (removed watches)",
                        style = WWType.labelSmall,
                        color = c.meta,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(selected) },
                enabled = active.isNotEmpty(),
            ) {
                Text("Save day", style = WWType.button, color = if (active.isEmpty()) c.meta else c.link)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", style = WWType.button, color = c.ink)
            }
        },
    )
}
