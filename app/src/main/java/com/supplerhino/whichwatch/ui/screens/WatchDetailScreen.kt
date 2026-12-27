package com.supplerhino.whichwatch.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.supplerhino.whichwatch.data.AppData
import com.supplerhino.whichwatch.data.PeriodType
import com.supplerhino.whichwatch.data.PhotoStore
import com.supplerhino.whichwatch.data.Watch
import com.supplerhino.whichwatch.data.formatLongDate
import com.supplerhino.whichwatch.data.lastWornDate
import com.supplerhino.whichwatch.data.lastWornLong
import com.supplerhino.whichwatch.data.parseIsoDate
import com.supplerhino.whichwatch.data.periodRange
import com.supplerhino.whichwatch.data.photoFor
import com.supplerhino.whichwatch.data.statusFor
import com.supplerhino.whichwatch.data.totalWearDays
import com.supplerhino.whichwatch.data.watchById
import com.supplerhino.whichwatch.data.wearDates
import com.supplerhino.whichwatch.ui.components.SecondaryButton
import com.supplerhino.whichwatch.ui.components.StatusLine
import com.supplerhino.whichwatch.ui.components.SubTopBar
import com.supplerhino.whichwatch.ui.components.WWIconButton
import com.supplerhino.whichwatch.ui.components.WWPanel
import com.supplerhino.whichwatch.ui.components.WatchFace
import com.supplerhino.whichwatch.ui.theme.WWTheme
import com.supplerhino.whichwatch.ui.theme.WWType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate

@Composable
fun WatchDetailScreen(
    watchId: String,
    data: AppData,
    today: LocalDate,
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    onDelete: (String, Boolean) -> Unit,
) {
    val c = WWTheme.colors
    val watch = data.watchById(watchId)
    if (watch == null) {
        Column(Modifier.fillMaxSize()) {
            SubTopBar(title = "Watch", onBack = onBack)
            Column(Modifier.padding(20.dp)) {
                Text("Watch not found", style = WWType.heading, color = c.ink)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "It may have been deleted. Head back to your collection.",
                    style = WWType.body,
                    color = c.body,
                )
            }
        }
        return
    }

    val status = data.statusFor(watch, today)
    val photo = data.photoFor(watch)
    val lastWorn = data.lastWornDate(watch.id)
    val dateAdded = parseIsoDate(watch.dateAdded)
    val wearCount = data.totalWearDays(watch.id)
    val wearDates = remember(data, watchId) { data.wearDates(watchId) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showOriginalPhoto by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        SubTopBar(
            title = watch.name.ifBlank { "Watch" },
            onBack = onBack,
            actions = {
                WWIconButton(description = "Edit watch", onClick = { onEdit(watch.id) }) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = null,
                        tint = c.ink,
                        modifier = Modifier.size(24.dp),
                    )
                }
            },
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 16.dp, bottom = 28.dp),
        ) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                val face = @Composable {
                    WatchFace(
                        watch = watch,
                        photo = photo,
                        status = status,
                        size = 150.dp,
                    )
                }
                if (photo != null) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(
                                role = Role.Button,
                                onClickLabel = "Open the original photo",
                            ) { showOriginalPhoto = true }
                            .semantics { contentDescription = "Open the original photo of ${watch.name}" },
                    ) {
                        face()
                    }
                } else {
                    face()
                }
            }
            if (photo != null) {
                Text(
                    text = "Tap the photo to open it full size.",
                    style = WWType.labelSmall,
                    color = c.meta,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = watch.name,
                style = WWType.display,
                color = c.ink,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            if (watch.brand.isNotBlank() || watch.model.isNotBlank()) {
                Text(
                    text = listOf(watch.brand, watch.model).filter { it.isNotBlank() }.joinToString(" · "),
                    style = WWType.label,
                    color = c.meta,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.Center,
            ) {
                StatusLine(status = status)
            }
            Text(
                text = lastWornLong(lastWorn, dateAdded, today),
                style = WWType.bodySmall,
                color = c.body,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
            )

            if (watch.removed) {
                Spacer(Modifier.height(12.dp))
                WWPanel(Modifier.fillMaxWidth(), borderColor = c.danger, background = c.panel) {
                    Text("Removed from your collection", style = WWType.title, color = c.ink)
                    Text(
                        text = "Its wear history is kept in past summaries and rankings. It can't be logged again.",
                        style = WWType.bodySmall,
                        color = c.body,
                        modifier = Modifier.padding(top = 3.dp),
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            WWPanel(Modifier.fillMaxWidth()) {
                Text("SPECS", style = WWType.label, color = c.meta)
                Spacer(Modifier.height(6.dp))
                SpecRow("Type", watch.typeLabel)
                if (watch.nickname.isNotBlank()) SpecRow("Nickname", watch.nickname)
                if (watch.caliber.isNotBlank()) SpecRow("Movement caliber", watch.caliber)
                if (watch.caseSize.isNotBlank()) SpecRow("Case size", watch.caseSize)
                watch.acquiredDate?.let { SpecRow("Acquired", it) }
                SpecRow("Date added", watch.dateAdded)
                if (watch.notes.isNotBlank()) SpecRow("Notes", watch.notes, multiline = true)
            }

            Spacer(Modifier.height(12.dp))
            WWPanel(Modifier.fillMaxWidth()) {
                Text("WEAR HISTORY", style = WWType.label, color = c.meta)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = wearCount.toString(),
                            style = WWType.total,
                            color = c.ink,
                        )
                        Text("TOTAL WEAR-DAYS", style = WWType.labelSmall, color = c.meta)
                    }
                    Column(Modifier.weight(1f)) {
                        PeriodType.entries.forEach { type ->
                            val range = periodRange(type, today)
                            val count = data.wearDays.count { day ->
                                day.watchId == watchId && parseIsoDate(day.date)?.let { it in range } == true
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 1.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(type.label, style = WWType.labelSmall, color = c.meta)
                                Text("$count", style = WWType.label, color = c.ink)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Text("RECENT WEAR DATES", style = WWType.label, color = c.meta)
                Spacer(Modifier.height(4.dp))
                if (wearDates.isEmpty()) {
                    Text("No wear days logged yet.", style = WWType.bodySmall, color = c.body)
                } else {
                    wearDates.take(12).forEach { date ->
                        Text(
                            text = formatLongDate(date),
                            style = WWType.body,
                            color = c.body,
                            modifier = Modifier.padding(vertical = 2.dp),
                        )
                    }
                    if (wearDates.size > 12) {
                        Text(
                            text = "and ${wearDates.size - 12} more",
                            style = WWType.labelSmall,
                            color = c.meta,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            SecondaryButton(
                text = "Edit watch",
                modifier = Modifier.fillMaxWidth(),
                onClick = { onEdit(watch.id) },
            )
            Spacer(Modifier.height(8.dp))
            SecondaryButton(
                text = "Delete watch",
                modifier = Modifier.fillMaxWidth(),
                contentColor = c.danger,
                onClick = { showDeleteDialog = true },
            )
        }
    }

    if (showDeleteDialog) {
        DeleteWatchDialog(
            watch = watch,
            wearDayCount = wearCount,
            onConfirm = { deleteHistory ->
                showDeleteDialog = false
                onDelete(watch.id, deleteHistory)
            },
            onDismiss = { showDeleteDialog = false },
        )
    }

    if (showOriginalPhoto && photo != null) {
        OriginalPhotoDialog(
            originalName = photo.originalName,
            watchName = watch.name,
            onDismiss = { showOriginalPhoto = false },
        )
    }
}

@Composable
private fun SpecRow(label: String, value: String, multiline: Boolean = false) {
    val c = WWTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = label.uppercase(),
            style = WWType.labelSmall,
            color = c.meta,
            modifier = Modifier.width(118.dp),
        )
        Text(
            text = value,
            style = if (multiline) WWType.body else WWType.body.copy(fontSize = 14.sp, lineHeight = 19.sp),
            color = c.ink,
            modifier = Modifier.weight(1f),
        )
    }
}

/** Delete confirmation: the history checkbox is unticked by default. */
@Composable
private fun DeleteWatchDialog(
    watch: Watch,
    wearDayCount: Int,
    onConfirm: (deleteHistory: Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val c = WWTheme.colors
    var deleteHistory by remember { mutableStateOf(false) }
    val historyLabel = if (wearDayCount == 1) {
        "Also delete its wear history (1 wear-day)"
    } else {
        "Also delete its wear history ($wearDayCount wear-days)"
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.panel,
        titleContentColor = c.ink,
        textContentColor = c.body,
        title = { Text("Delete ${watch.name}?", style = WWType.heading, color = c.ink) },
        text = {
            Column {
                Text(
                    text = "This removes the watch from your collection, Today, Summary and the calendar.",
                    style = WWType.body,
                    color = c.body,
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("deleteHistoryRow")
                        .clickable(role = Role.Checkbox) { deleteHistory = !deleteHistory }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = deleteHistory,
                        onCheckedChange = { deleteHistory = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = c.danger,
                            uncheckedColor = c.ink,
                            checkmarkColor = c.panel,
                        ),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(historyLabel, style = WWType.body, color = c.ink)
                }
                Text(
                    text = if (deleteHistory) {
                        "Its wear history will be deleted too."
                    } else {
                        "Its wear history stays in past summaries and rankings."
                    },
                    style = WWType.labelSmall,
                    color = c.meta,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(deleteHistory) }) {
                Text("Delete", style = WWType.button, color = c.danger)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", style = WWType.button, color = c.ink)
            }
        },
    )
}

/** Full-screen zoomable view of the stored original; the original file is read-only. */
@Composable
private fun OriginalPhotoDialog(
    originalName: String,
    watchName: String,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = originalName) {
        value = withContext(Dispatchers.IO) {
            PhotoStore(context).loadOrientedFile(originalName, maxDim = 2048)?.asImageBitmap()
        }
    }
    var scale by remember { mutableFloatStateOf(1f) }
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
        ) {
            val bmp = bitmap
            if (bmp != null) {
                Image(
                    bitmap = bmp,
                    contentDescription = "Original photo of $watchName",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(originalName) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                scale = (scale * zoom).coerceIn(1f, 6f)
                                val limitX = size.width * scale
                                val limitY = size.height * scale
                                panX = (panX + pan.x).coerceIn(-limitX, limitX)
                                panY = (panY + pan.y).coerceIn(-limitY, limitY)
                            }
                        }
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            translationX = panX
                            translationY = panY
                        },
                )
            } else {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(20.dp)
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0x99000000))
                    .semantics { contentDescription = "Close photo" }
                    .clickable(role = Role.Button, onClick = onDismiss),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp),
                )
            }
            Text(
                text = if (scale > 1f) "Drag to pan · pinch to zoom" else "Pinch to zoom",
                style = WWType.labelSmall,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(24.dp),
            )
        }
    }
}
