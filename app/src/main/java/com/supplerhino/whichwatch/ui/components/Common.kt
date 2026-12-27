package com.supplerhino.whichwatch.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.supplerhino.whichwatch.data.Photo
import com.supplerhino.whichwatch.data.PhotoStore
import com.supplerhino.whichwatch.data.Watch
import com.supplerhino.whichwatch.data.WatchStatus
import com.supplerhino.whichwatch.ui.theme.WWColors
import com.supplerhino.whichwatch.ui.theme.WWTheme
import com.supplerhino.whichwatch.ui.theme.WWType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.math.roundToInt

/** Today's local date, refreshed once a minute so the screen rolls over at midnight. */
@Composable
fun rememberToday(): LocalDate {
    val today by produceState(initialValue = LocalDate.now()) {
        while (true) {
            value = LocalDate.now()
            delay(60_000)
        }
    }
    return today
}

@Composable
fun Wordmark(modifier: Modifier = Modifier, colors: WWColors = WWTheme.colors) {
    Text(
        text = buildAnnotatedString {
            append("WhichWatch")
            val dot = if (colors.dark) colors.gold else colors.plum
            withStyle(SpanStyle(color = dot)) { append(".") }
        },
        style = WWType.wordmark,
        color = colors.ink,
        maxLines = 1,
        modifier = modifier,
    )
}

/** Top bar on the main screens: brand mark and wordmark on the left, settings on the right. */
@Composable
fun AppTopBar(onSettings: () -> Unit) {
    val c = WWTheme.colors
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BrandMark(size = 32.dp)
            Spacer(Modifier.width(9.dp))
            Wordmark(modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .semantics { contentDescription = "Settings" }
                    .clickable(role = Role.Button, onClickLabel = "Open settings", onClick = onSettings),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = null,
                    tint = c.ink,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(c.border),
        )
    }
}

/** Top bar on pushed screens: back button, title and optional actions. */
@Composable
fun SubTopBar(
    title: String,
    onBack: () -> Unit,
    actions: @Composable () -> Unit = {},
) {
    val c = WWTheme.colors
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .semantics { contentDescription = "Back" }
                    .clickable(role = Role.Button, onClickLabel = "Go back", onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = null,
                    tint = c.ink,
                    modifier = Modifier.size(24.dp),
                )
            }
            Text(
                text = title,
                style = WWType.heading,
                color = c.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 4.dp),
            )
            actions()
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(c.border),
        )
    }
}

@Composable
fun WWPanel(
    modifier: Modifier = Modifier,
    borderColor: Color = WWTheme.colors.panelBorder,
    background: Color = WWTheme.colors.panel,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(background)
            .border(1.dp, borderColor, shape)
            .padding(16.dp),
        content = { content() },
    )
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    minHeight: Dp = 52.dp,
) {
    val c = WWTheme.colors
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = modifier
            .heightIn(min = minHeight)
            .clip(shape)
            .background(if (enabled) c.ctaBg else c.control)
            .border(1.dp, if (enabled) c.ctaBg else c.cardEdge, shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = WWType.button,
            color = if (enabled) c.ctaText else c.meta,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    minHeight: Dp = 48.dp,
    contentColor: Color = WWTheme.colors.ink,
) {
    val c = WWTheme.colors
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = modifier
            .heightIn(min = minHeight)
            .clip(shape)
            .background(c.panel)
            .border(1.dp, c.cardEdge, shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = WWType.button.copy(fontSize = 14.sp, lineHeight = 18.sp),
            color = if (enabled) contentColor else contentColor.copy(alpha = 0.45f),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun TextAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = WWTheme.colors.link,
) {
    Box(
        modifier = modifier
            .heightIn(min = 44.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, style = WWType.button.copy(fontSize = 14.sp, lineHeight = 18.sp), color = color)
    }
}

@Composable
fun WWChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    minHeight: Dp = 44.dp,
    role: Role = Role.RadioButton,
) {
    val c = WWTheme.colors
    val shape = RoundedCornerShape(999.dp)
    Box(
        modifier = modifier
            .heightIn(min = minHeight)
            .clip(shape)
            .background(if (selected) c.ctaBg else c.panel)
            .border(1.dp, if (selected) c.ctaBg else c.cardEdge, shape)
            .selectable(
                selected = selected,
                role = role,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = WWType.label,
            color = if (selected) c.ctaText else c.ink,
            maxLines = 1,
        )
    }
}

@Composable
fun WWTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    error: String? = null,
    required: Boolean = false,
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    val c = WWTheme.colors
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = (if (required) "$label *" else label).uppercase(),
            style = WWType.label,
            color = if (error != null) c.danger else c.meta,
        )
        Spacer(Modifier.height(5.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = if (placeholder.isNotEmpty()) {
                { Text(placeholder, style = WWType.body, color = c.meta) }
            } else {
                null
            },
            textStyle = WWType.body,
            isError = error != null,
            singleLine = singleLine,
            minLines = minLines,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = c.ink,
                unfocusedTextColor = c.ink,
                errorTextColor = c.ink,
                cursorColor = c.link,
                focusedBorderColor = c.ink,
                unfocusedBorderColor = c.cardEdge,
                errorBorderColor = c.danger,
                focusedContainerColor = c.panel,
                unfocusedContainerColor = c.panel,
                errorContainerColor = c.panel,
                focusedPlaceholderColor = c.meta,
                unfocusedPlaceholderColor = c.meta,
            ),
        )
        if (error != null) {
            Spacer(Modifier.height(4.dp))
            Text(text = error, style = WWType.labelSmall, color = c.danger)
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    meta: String? = null,
    onMeta: Color = WWTheme.colors.meta,
    onTitle: Color = WWTheme.colors.ink,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title,
            style = WWType.heading,
            color = onTitle,
            modifier = Modifier
                .weight(1f, fill = false)
                .padding(end = 8.dp)
                .semantics { heading() },
        )
        if (meta != null) {
            Text(text = meta.uppercase(), style = WWType.labelSmall, color = onMeta)
        }
    }
}

@Composable
fun MarkerKeyPanel(
    modifier: Modifier = Modifier,
    onPlumPanel: Boolean = false,
    background: Color = WWTheme.colors.panel,
    borderColor: Color = WWTheme.colors.panelBorder,
) {
    val c = WWTheme.colors
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(background)
            .border(1.dp, borderColor, shape)
            .padding(horizontal = 18.dp, vertical = 16.dp),
    ) {
        Text(
            text = "BEZEL MARKERS",
            style = WWType.label,
            color = if (onPlumPanel) c.onPlumMeta else c.meta,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Each watch shows its status as a triangle on its bezel.",
            style = WWType.bodySmall,
            color = if (onPlumPanel) c.onPlum else c.body,
        )
        Spacer(Modifier.height(10.dp))
        MarkerKey(onPlumPanel = onPlumPanel)
    }
}

/** Decorative icon button with a 48dp touch target. */
@Composable
fun WWIconButton(
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .semantics { contentDescription = description }
            .clickable(enabled = enabled, role = Role.Button, onClickLabel = description, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

// ---------------------------------------------------------------------------
// Watch faces, tiles and cards
// ---------------------------------------------------------------------------

@Composable
fun rememberThumbnail(photo: Photo?): ImageBitmap? {
    val context = LocalContext.current
    val key = photo?.let { "${it.id}|${it.originalName}|${it.thumbnailName}|${it.focalX}|${it.focalY}|${it.zoom}" }
    return produceState<ImageBitmap?>(initialValue = null, key1 = key) {
        value = if (photo == null) {
            null
        } else {
            withContext(Dispatchers.IO) {
                PhotoStore(context).ensureThumbnail(photo)?.asImageBitmap()
            }
        }
    }.value
}

@Composable
fun MonogramDisc(
    name: String,
    size: Dp,
    modifier: Modifier = Modifier,
    background: Color = WWTheme.colors.ctaBg,
    ink: Color = WWTheme.colors.ctaText,
) {
    val letter = name.trim().take(1).uppercase().ifEmpty { "?" }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(background),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = letter,
            color = ink,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.42f).sp,
            style = WWType.title,
        )
    }
}

/**
 * Round bezel with the status triangle, showing the watch's thumbnail or a
 * monogram disc when it has no photo.
 */
@Composable
fun WatchFace(
    watch: Watch,
    photo: Photo?,
    status: WatchStatus,
    size: Dp,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    selected: Boolean = false,
    onPlumPanel: Boolean = false,
    describe: Boolean = true,
) {
    val c = WWTheme.colors
    val bitmap = rememberThumbnail(photo)
    WatchBezel(
        status = status,
        size = size,
        compact = compact,
        onSelected = selected,
        onPlumPanel = onPlumPanel,
        describe = describe,
        modifier = modifier,
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(size * if (compact) 0.72f else 0.70f)
                    .clip(CircleShape),
            )
        } else {
            MonogramDisc(
                name = watch.name,
                size = size * 0.56f,
                background = c.ctaBg,
                ink = c.ctaText,
            )
        }
    }
}

/** Today tile: rounded-square case, round bezel, name and LCD strip with type + last worn. */
@Composable
fun WatchTile(
    watch: Watch,
    photo: Photo?,
    status: WatchStatus,
    selected: Boolean,
    lastWornShort: String,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = WWTheme.colors
    val shape = RoundedCornerShape(12.dp)
    val bg = if (selected) c.selected else c.tileBg
    val ink = if (selected) c.selectedInk else c.ink
    val edge = if (selected) c.selectedEdge else c.cardEdge
    val lcdBg = if (selected) c.lcdSelectedBg else c.lcdBg
    val lcdInk = if (selected) c.lcdSelectedInk else c.lcdInk

    Column(
        modifier = modifier
            .heightIn(min = 108.dp)
            .clip(shape)
            .background(bg)
            .border(if (selected) 2.dp else 1.5.dp, edge, shape)
            .toggleable(
                value = selected,
                role = Role.Checkbox,
                onValueChange = { onToggle() },
            )
            .semantics(mergeDescendants = true) {
                contentDescription =
                    "${watch.name}. ${watch.typeLabel}. $lastWornShort. Status: ${status.label}. ${if (selected) "Selected" else "Not selected"}."
            }
            .padding(horizontal = 9.dp, vertical = 8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box {
                WatchFace(
                    watch = watch,
                    photo = photo,
                    status = status,
                    size = 54.dp,
                    selected = selected,
                    describe = false,
                )
                if (selected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(c.badgeBg)
                            .border(2.dp, bg, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = c.badgeInk,
                            modifier = Modifier.size(11.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            // Fixed two-line slot so every Today tile keeps the same height.
            Text(
                text = watch.name,
                style = WWType.title,
                color = ink,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(4.dp))
                .background(lcdBg)
                .padding(horizontal = 6.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = watch.typeLabel.uppercase(),
                style = WWType.lcdStrip,
                color = lcdInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = lastWornShort,
                style = WWType.lcdStrip,
                color = lcdInk,
                maxLines = 1,
            )
        }
    }
}

/** Collection card: rounded-square card with bezel face, name and meta line. */
@Composable
fun WatchCard(
    watch: Watch,
    photo: Photo?,
    status: WatchStatus,
    lastWornShort: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = WWTheme.colors
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(c.tileBg)
            .border(1.dp, c.cardEdge, shape)
            .clickable(role = Role.Button, onClickLabel = "Open ${watch.name}", onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 11.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        WatchFace(
            watch = watch,
            photo = photo,
            status = status,
            size = 100.dp,
        )
        Spacer(Modifier.height(7.dp))
        // Fixed two-line name and meta slots keep every card the same height
        // regardless of name or type length, so the grid gaps stay even.
        Text(
            text = watch.name,
            style = WWType.title,
            color = c.ink,
            textAlign = TextAlign.Center,
            minLines = 2,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "${watch.typeLabel} · $lastWornShort".uppercase(),
            style = WWType.labelSmall,
            color = c.meta,
            textAlign = TextAlign.Center,
            minLines = 2,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

// ---------------------------------------------------------------------------
// LCD charts and status
// ---------------------------------------------------------------------------

/** 14-segment skewed LCD bar. [fraction] is 0..1 of the top wear count. */
@Composable
fun LcdBar(
    fraction: Float,
    modifier: Modifier = Modifier,
    segments: Int = 14,
) {
    val c = WWTheme.colors
    Canvas(modifier = modifier.fillMaxWidth().height(9.dp)) {
        val gap = 2.dp.toPx()
        val segW = (size.width - gap * (segments - 1)) / segments
        val skew = size.height * 0.25f
        val lit = (fraction.coerceIn(0f, 1f) * segments).roundToInt()
        for (i in 0 until segments) {
            val x = i * (segW + gap)
            val path = Path().apply {
                moveTo(x + skew, 0f)
                lineTo(x + segW + skew, 0f)
                lineTo(x + segW, size.height)
                lineTo(x, size.height)
                close()
            }
            drawPath(path, color = if (i < lit) c.barOn else c.barOff)
        }
    }
}

/** 7-day wear register strip: skewed LCD cells with M T W T F S S under them. */
@Composable
fun WearRegister(
    register: List<Pair<DayOfWeek, Boolean>>,
    registerCount: Int,
    modifier: Modifier = Modifier,
) {
    val c = WWTheme.colors
    val shape = RoundedCornerShape(8.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(c.registerBg)
            .border(1.dp, c.panelBorder, shape)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text("WEAR REGISTER", style = WWType.labelSmall, color = c.registerInk)
            Text("THIS WEEK · $registerCount WORN", style = WWType.labelSmall, color = c.registerInk)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.Bottom) {
            register.forEach { (day, lit) ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Canvas(Modifier.size(11.dp, 12.dp)) {
                        val skew = size.height * 0.25f
                        val path = Path().apply {
                            moveTo(skew, 0f)
                            lineTo(size.width + skew, 0f)
                            lineTo(size.width, size.height)
                            lineTo(0f, size.height)
                            close()
                        }
                        drawPath(path, color = if (lit) c.registerOn else c.registerOff)
                    }
                    Text(
                        text = day.name.take(1),
                        style = WWType.labelSmall.copy(fontSize = 10.sp, lineHeight = 11.sp),
                        color = c.registerInk,
                    )
                }
            }
        }
    }
}

/** Small status dot + label for watch detail. */
@Composable
fun StatusLine(status: WatchStatus, modifier: Modifier = Modifier) {
    val c = WWTheme.colors
    val dot = when (status) {
        WatchStatus.WornRecently -> c.markTop
        WatchStatus.CollectingDust -> c.markLeft
        WatchStatus.SellPrompt -> c.markBottom
        WatchStatus.NeverWorn -> c.markRight
    }
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Box(
            modifier = Modifier
                .size(11.dp)
                .clip(CircleShape)
                .background(dot)
                .border(1.2.dp, c.markEdge, CircleShape),
        )
        Text(status.label, style = WWType.labelSmall, color = c.meta)
    }
}
