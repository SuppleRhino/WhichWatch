package com.supplerhino.whichwatch.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.supplerhino.whichwatch.data.AppData
import com.supplerhino.whichwatch.data.PeriodSummary
import com.supplerhino.whichwatch.data.PeriodType
import com.supplerhino.whichwatch.data.Watch
import com.supplerhino.whichwatch.data.WatchStatus
import com.supplerhino.whichwatch.data.buildSummary
import com.supplerhino.whichwatch.data.parseIsoDate
import com.supplerhino.whichwatch.data.periodRange
import com.supplerhino.whichwatch.data.photoFor
import com.supplerhino.whichwatch.data.plural
import com.supplerhino.whichwatch.data.statusFor
import com.supplerhino.whichwatch.ui.components.AppTopBar
import com.supplerhino.whichwatch.ui.components.LcdBar
import com.supplerhino.whichwatch.ui.components.SectionHeader
import com.supplerhino.whichwatch.ui.components.WWIconButton
import com.supplerhino.whichwatch.ui.components.WWPanel
import com.supplerhino.whichwatch.ui.components.WatchFace
import com.supplerhino.whichwatch.ui.components.WearRegister
import com.supplerhino.whichwatch.ui.theme.WWTheme
import com.supplerhino.whichwatch.ui.theme.WWType
import java.time.LocalDate
import java.util.Locale
import kotlin.math.roundToInt

private fun periodWord(type: PeriodType): String = when (type) {
    PeriodType.WEEK -> "week"
    PeriodType.MONTH -> "month"
    PeriodType.QUARTER -> "quarter"
    PeriodType.YEAR -> "year"
}

private fun periodUpper(type: PeriodType): String = when (type) {
    PeriodType.WEEK -> "WEEK"
    PeriodType.MONTH -> "MONTH"
    PeriodType.QUARTER -> "QUARTER"
    PeriodType.YEAR -> "YEAR"
}

@Composable
fun SummaryScreen(
    data: AppData,
    today: LocalDate,
    onSettings: () -> Unit,
    onOpenWatch: (String) -> Unit,
) {
    val c = WWTheme.colors
    var periodTypeName by rememberSaveable { mutableStateOf(PeriodType.MONTH.name) }
    var anchorIso by rememberSaveable { mutableStateOf(today.toString()) }
    val periodType = PeriodType.entries.firstOrNull { it.name == periodTypeName } ?: PeriodType.MONTH
    val anchor = parseIsoDate(anchorIso) ?: today
    val range = remember(periodType, anchor) { periodRange(periodType, anchor) }
    val summary = remember(data, range, today) { buildSummary(data, range, today) }
    val atCurrentPeriod = range.contains(today)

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
            Text("Summary", style = WWType.display, color = c.ink)

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                PeriodType.entries.forEach { type ->
                    val selected = type == periodType
                    val shape = RoundedCornerShape(999.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                            .background(if (selected) c.ctaBg else c.panel, shape)
                            .border(1.dp, if (selected) c.ctaBg else c.cardEdge, shape)
                            .clickable(role = Role.Tab) {
                                periodTypeName = type.name
                                anchorIso = today.toString()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = type.label,
                            style = WWType.label.copy(fontSize = 11.sp),
                            color = if (selected) c.ctaText else c.ink,
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                WWIconButton(
                    description = "Previous ${periodWord(periodType)}",
                    onClick = { anchorIso = range.shifted(-1).start.toString() },
                ) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = null, tint = c.ink)
                }
                Text(
                    text = range.label().uppercase(Locale.UK),
                    style = WWType.label,
                    color = c.ink,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
                WWIconButton(
                    description = "Next ${periodWord(periodType)}",
                    enabled = !atCurrentPeriod,
                    onClick = { anchorIso = range.shifted(1).start.toString() },
                ) {
                    Icon(
                        Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = if (atCurrentPeriod) c.meta.copy(alpha = 0.4f) else c.ink,
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            StatsPanel(summary)
            Spacer(Modifier.height(10.dp))
            WearRegister(register = summary.register, registerCount = summary.registerCount)

            Spacer(Modifier.height(18.dp))
            SectionHeader(
                title = "Most worn",
                meta = "${plural(summary.stats.totalWears, "wear")} · ${summary.stats.watchesWorn} of ${summary.stats.collectionSize} watches",
            )
            Spacer(Modifier.height(6.dp))
            if (summary.ranking.isEmpty()) {
                WWPanel(Modifier.fillMaxWidth()) {
                    Text(
                        text = "No wears logged this ${periodWord(periodType)}.",
                        style = WWType.heading,
                        color = c.ink,
                    )
                    Text(
                        text = "Log a watch on Today or in the calendar and it will show up here.",
                        style = WWType.bodySmall,
                        color = c.body,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            } else {
                RankingList(data, summary, today, onOpenWatch)
            }

            Spacer(Modifier.height(18.dp))
            SectionHeader(
                title = "Collecting dust",
                meta = "Over ${data.settings.dustThresholdDays} days",
            )
            Spacer(Modifier.height(6.dp))
            if (summary.dust.isEmpty()) {
                WWPanel(Modifier.fillMaxWidth()) {
                    Text("Nothing is collecting dust.", style = WWType.body, color = c.ink)
                    Text(
                        text = "Every watch has been worn within the last ${data.settings.dustThresholdDays} days.",
                        style = WWType.bodySmall,
                        color = c.body,
                        modifier = Modifier.padding(top = 3.dp),
                    )
                }
            } else {
                Column(Modifier.fillMaxWidth()) {
                    summary.dust.forEachIndexed { index, entry ->
                        UnwornRow(
                            data = data,
                            watch = entry.watch,
                            status = data.statusFor(entry.watch, today),
                            days = entry.days,
                            onPlumPanel = false,
                            onClick = { onOpenWatch(entry.watch.id) },
                        )
                        if (index < summary.dust.lastIndex) DividerLine()
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            SellPanel(data, summary, today, onOpenWatch)

            Spacer(Modifier.height(18.dp))
            RotationInsights(summary, periodType)
        }
    }
}

@Composable
private fun StatsPanel(summary: PeriodSummary) {
    val c = WWTheme.colors
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(c.statsBg, shape)
            .border(1.dp, c.cardEdge, shape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = summary.stats.totalWears.toString(),
                style = WWType.total,
                color = c.statsInk,
            )
            Text("WEARS", style = WWType.labelSmall, color = c.statsMeta)
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = summary.stats.loggedDays.toString(),
                style = WWType.total,
                color = c.statsInk,
            )
            Text("DAYS LOGGED", style = WWType.labelSmall, color = c.statsMeta)
        }
        Column(Modifier.weight(1.3f)) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = summary.stats.watchesWorn.toString(),
                    style = WWType.total,
                    color = c.statsInk,
                )
                Text(
                    text = "/${summary.stats.collectionSize}",
                    style = WWType.title,
                    color = c.statsInk,
                    modifier = Modifier.padding(start = 2.dp, bottom = 2.dp),
                )
            }
            Text("WATCHES WORN", style = WWType.labelSmall, color = c.statsMeta)
        }
    }
}

@Composable
private fun RankingList(
    data: AppData,
    summary: PeriodSummary,
    today: LocalDate,
    onOpenWatch: (String) -> Unit,
) {
    val c = WWTheme.colors
    val maxWears = summary.ranking.firstOrNull()?.wears ?: 1
    Column(Modifier.fillMaxWidth()) {
        summary.ranking.forEachIndexed { index, entry ->
            val watch = entry.watch
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button, onClickLabel = "Open ${watch.name}") {
                        onOpenWatch(watch.id)
                    }
                    .padding(vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = (index + 1).toString(),
                    style = WWType.label,
                    color = c.meta,
                    modifier = Modifier.width(22.dp),
                )
                WatchFace(
                    watch = watch,
                    photo = data.photoFor(watch),
                    status = data.statusFor(watch, today),
                    size = 40.dp,
                    compact = true,
                )
                Spacer(Modifier.width(9.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = watch.name,
                            style = WWType.title,
                            color = c.ink,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = entry.wears.toString(),
                            style = WWType.totalSmall,
                            color = c.ink,
                            modifier = Modifier.padding(end = 4.dp),
                        )
                    }
                    Text(
                        text = if (watch.removed) "REMOVED · ${watch.typeLabel}".uppercase() else watch.typeLabel.uppercase(),
                        style = WWType.labelSmall,
                        color = c.meta,
                    )
                    LcdBar(
                        fraction = entry.wears.toFloat() / maxWears.toFloat(),
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
            if (index < summary.ranking.lastIndex) DividerLine()
        }
    }
}

@Composable
private fun DividerLine() {
    HorizontalDivider(color = WWTheme.colors.border, thickness = 1.dp)
}

@Composable
private fun UnwornRow(
    data: AppData,
    watch: Watch,
    status: WatchStatus,
    days: Long,
    onPlumPanel: Boolean,
    onClick: () -> Unit,
) {
    val c = WWTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClickLabel = "Open ${watch.name}", onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WatchFace(
            watch = watch,
            photo = data.photoFor(watch),
            status = status,
            size = 40.dp,
            compact = true,
            onPlumPanel = onPlumPanel,
        )
        Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = watch.name,
                style = WWType.title,
                color = if (onPlumPanel) c.onPlum else c.ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = watch.typeLabel.uppercase(),
                style = WWType.labelSmall,
                color = if (onPlumPanel) c.onPlumMeta else c.meta,
            )
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = days.toString(),
                style = WWType.totalSmall,
                color = if (onPlumPanel) c.onPlum else c.ink,
            )
            Text(
                text = if (days == 1L) "DAY" else "DAYS",
                style = WWType.labelSmall,
                color = if (onPlumPanel) c.onPlumMeta else c.meta,
            )
        }
    }
}

@Composable
private fun SellPanel(
    data: AppData,
    summary: PeriodSummary,
    today: LocalDate,
    onOpenWatch: (String) -> Unit,
) {
    val c = WWTheme.colors
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(c.plumPanel, shape)
            .border(1.dp, c.plumPanel, shape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        SectionHeader(
            title = "Should these be sold?",
            meta = "Over ${data.settings.sellThresholdMonths} months",
            onTitle = c.onPlum,
            onMeta = c.onPlumMeta,
        )
        Spacer(Modifier.height(4.dp))
        if (summary.sell.isEmpty()) {
            Text(
                text = "Nothing is over the sell threshold yet.",
                style = WWType.bodySmall,
                color = c.onPlum,
            )
        } else {
            summary.sell.forEachIndexed { index, entry ->
                UnwornRow(
                    data = data,
                    watch = entry.watch,
                    status = data.statusFor(entry.watch, today),
                    days = entry.days,
                    onPlumPanel = true,
                    onClick = { onOpenWatch(entry.watch.id) },
                )
                if (index < summary.sell.lastIndex) {
                    HorizontalDivider(color = c.onPlumMeta.copy(alpha = 0.35f), thickness = 1.dp)
                }
            }
        }
    }
}

@Composable
private fun RotationInsights(summary: PeriodSummary, periodType: PeriodType) {
    val c = WWTheme.colors
    val word = periodWord(periodType)
    Column(Modifier.fillMaxWidth()) {
        SectionHeader(title = "Rotation insights", meta = "All time")
        Spacer(Modifier.height(6.dp))

        Text("WEEKDAY PATTERN", style = WWType.labelSmall, color = c.meta)
        Spacer(Modifier.height(3.dp))
        summary.weekdays.forEach { entry ->
            val day = entry.day.name.take(3).lowercase().replaceFirstChar { it.uppercase() }
            val line = if (entry.totalWears == 0 || entry.topWatch == null) {
                "$day · 0 wears"
            } else {
                "$day · ${plural(entry.totalWears, "wear")} · ${entry.topWatch.name} (${entry.topWatchWears})"
            }
            Text(
                text = line,
                style = WWType.label.copy(fontSize = 11.sp, lineHeight = 17.sp),
                color = c.body,
                modifier = Modifier.padding(vertical = 1.dp),
            )
        }

        Spacer(Modifier.height(10.dp))
        Text("TYPE MIX · THIS ${periodUpper(periodType)}", style = WWType.labelSmall, color = c.meta)
        Spacer(Modifier.height(3.dp))
        if (summary.typeMix.isEmpty()) {
            Text(
                text = "No wears logged this $word to compare types.",
                style = WWType.bodySmall,
                color = c.body,
            )
        } else {
            val top = summary.typeMix.first()
            Text(
                text = "${top.label} takes ${top.count} of ${summary.stats.totalWears} wears.",
                style = WWType.bodySmall,
                color = c.ink,
            )
            Text(
                text = summary.typeMix.joinToString(" · ") { "${it.label} ${it.count}" },
                style = WWType.label.copy(fontSize = 11.sp, lineHeight = 17.sp),
                color = c.body,
                modifier = Modifier.padding(top = 2.dp),
            )
        }

        Spacer(Modifier.height(10.dp))
        Text("COLLECTION UTILISATION", style = WWType.labelSmall, color = c.meta)
        Spacer(Modifier.height(3.dp))
        val utilisation = if (summary.stats.collectionSize == 0) {
            0
        } else {
            (summary.stats.watchesWorn * 100.0 / summary.stats.collectionSize).roundToInt()
        }
        Text(
            text = if (summary.stats.totalWears == 0) {
                "No wears logged this $word."
            } else {
                "Worn ${summary.stats.watchesWorn} of ${summary.stats.collectionSize} watches this $word ($utilisation%)."
            },
            style = WWType.bodySmall,
            color = c.ink,
        )

        Spacer(Modifier.height(10.dp))
        Text("ALL-TIME LEADERS", style = WWType.labelSmall, color = c.meta)
        Spacer(Modifier.height(3.dp))
        if (summary.allTimeLeaders.isEmpty()) {
            Text("No wear history yet.", style = WWType.bodySmall, color = c.body)
        } else {
            summary.allTimeLeaders.take(3).forEachIndexed { index, entry ->
                Text(
                    text = "${index + 1}. ${entry.watch.name} · ${plural(entry.wears, "wear-day")}",
                    style = WWType.bodySmall,
                    color = c.ink,
                    modifier = Modifier.padding(vertical = 1.dp),
                )
            }
        }
    }
}
