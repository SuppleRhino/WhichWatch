package com.supplerhino.whichwatch.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import com.supplerhino.whichwatch.data.AppData
import com.supplerhino.whichwatch.data.PhotoStore
import com.supplerhino.whichwatch.data.WATCH_TYPES
import com.supplerhino.whichwatch.data.Watch
import com.supplerhino.whichwatch.data.WatchType
import com.supplerhino.whichwatch.data.newId
import com.supplerhino.whichwatch.data.parseIsoDate
import com.supplerhino.whichwatch.data.photoFor
import com.supplerhino.whichwatch.data.squareCrop
import com.supplerhino.whichwatch.data.watchById
import com.supplerhino.whichwatch.ui.components.PrimaryButton
import com.supplerhino.whichwatch.ui.components.SecondaryButton
import com.supplerhino.whichwatch.ui.components.SubTopBar
import com.supplerhino.whichwatch.ui.components.TextAction
import com.supplerhino.whichwatch.ui.components.WWChip
import com.supplerhino.whichwatch.ui.components.WWPanel
import com.supplerhino.whichwatch.ui.components.WWTextField
import com.supplerhino.whichwatch.ui.theme.WWTheme
import com.supplerhino.whichwatch.ui.theme.WWType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Add or edit a watch. The cover photo is optional: the empty square carries
 * the "Choose photo" and "Take photo" buttons; once a photo is picked, the
 * square becomes a live crop preview with drag, pinch and zoom controls.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WatchFormScreen(
    watchId: String?,
    data: AppData,
    today: LocalDate,
    onBack: () -> Unit,
    onSave: (Watch, Uri?, Boolean, Float, Float, Float) -> Unit,
) {
    val c = WWTheme.colors
    val context = LocalContext.current
    val existing = watchId?.let { data.watchById(it) }
    val isEditing = watchId != null

    if (isEditing && existing == null) {
        Column(Modifier.fillMaxSize()) {
            SubTopBar(title = "Edit watch", onBack = onBack)
            Column(Modifier.padding(20.dp)) {
                Text("Watch not found", style = WWType.heading, color = c.ink)
            }
        }
        return
    }

    val existingPhoto = existing?.let { data.photoFor(it) }
    val stateKey = watchId ?: "new"

    var name by rememberSaveable(stateKey) { mutableStateOf(existing?.name ?: "") }
    var typeName by rememberSaveable(stateKey) { mutableStateOf(existing?.type?.name ?: WatchType.AUTOMATIC.name) }
    var customType by rememberSaveable(stateKey) { mutableStateOf(existing?.customType ?: "") }
    var brand by rememberSaveable(stateKey) { mutableStateOf(existing?.brand ?: "") }
    var model by rememberSaveable(stateKey) { mutableStateOf(existing?.model ?: "") }
    var nickname by rememberSaveable(stateKey) { mutableStateOf(existing?.nickname ?: "") }
    var caliber by rememberSaveable(stateKey) { mutableStateOf(existing?.caliber ?: "") }
    var caseSize by rememberSaveable(stateKey) { mutableStateOf(existing?.caseSize ?: "") }
    var acquiredDate by rememberSaveable(stateKey) { mutableStateOf(existing?.acquiredDate ?: "") }
    var dateAdded by rememberSaveable(stateKey) { mutableStateOf(existing?.dateAdded ?: today.toString()) }
    var notes by rememberSaveable(stateKey) { mutableStateOf(existing?.notes ?: "") }

    var pickedUriString by rememberSaveable(stateKey) { mutableStateOf<String?>(null) }
    var cameraUriString by rememberSaveable(stateKey) { mutableStateOf<String?>(null) }
    var removePhoto by rememberSaveable(stateKey) { mutableStateOf(false) }
    var focalX by rememberSaveable(stateKey) { mutableFloatStateOf(existingPhoto?.focalX ?: 0.5f) }
    var focalY by rememberSaveable(stateKey) { mutableFloatStateOf(existingPhoto?.focalY ?: 0.5f) }
    var zoom by rememberSaveable(stateKey) { mutableFloatStateOf(existingPhoto?.zoom ?: 1f) }

    var submitted by remember { mutableStateOf(false) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var customTypeError by remember { mutableStateOf<String?>(null) }
    var acquiredError by remember { mutableStateOf<String?>(null) }
    var dateAddedError by remember { mutableStateOf<String?>(null) }

    val selectedType = WatchType.entries.firstOrNull { it.name == typeName } ?: WatchType.AUTOMATIC
    val pickedUri = pickedUriString?.toUri()

    fun useNewPhoto(uri: Uri) {
        pickedUriString = uri.toString()
        removePhoto = false
        focalX = 0.5f
        focalY = 0.5f
        zoom = 1f
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) useNewPhoto(uri)
    }
    val takePicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val uri = cameraUriString?.toUri()
        if (ok && uri != null) useNewPhoto(uri)
    }

    val choosePhoto: () -> Unit = {
        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }
    val takePhoto: () -> Unit = {
        val dir = File(context.cacheDir, "camera")
        if (!dir.exists()) dir.mkdirs()
        val file = File(dir, "watch_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
        cameraUriString = uri.toString()
        takePicture.launch(uri)
    }

    val previewBitmap by produceState<ImageBitmap?>(
        initialValue = null,
        key1 = pickedUriString,
        key2 = if (removePhoto) null else existingPhoto?.originalName,
    ) {
        value = withContext(Dispatchers.IO) {
            val store = PhotoStore(context)
            val bmp = when {
                pickedUri != null -> store.loadOrientedUri(pickedUri, maxDim = 1400)
                !removePhoto && existingPhoto != null -> store.loadOrientedFile(existingPhoto.originalName, maxDim = 1400)
                else -> null
            }
            bmp?.asImageBitmap()
        }
    }
    val hasPhoto = previewBitmap != null

    fun validate(): Boolean {
        nameError = if (name.isBlank()) "Add a name for this watch." else null
        customTypeError = if (selectedType == WatchType.OTHER && customType.isBlank()) "Name the type." else null
        acquiredError = if (acquiredDate.isNotBlank() && parseIsoDate(acquiredDate) == null) {
            "Use a date like 2024-05-17."
        } else {
            null
        }
        dateAddedError = if (parseIsoDate(dateAdded) == null) "Use a date like 2024-05-17." else null
        return nameError == null && customTypeError == null && acquiredError == null && dateAddedError == null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
    ) {
        SubTopBar(title = if (isEditing) "Edit watch" else "Add watch", onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 14.dp, bottom = 28.dp),
        ) {
            WWPanel(Modifier.fillMaxWidth()) {
                Text("COVER PHOTO", style = WWType.label, color = c.meta)
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(220.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(c.control)
                            .border(1.dp, c.cardEdge, RoundedCornerShape(12.dp))
                            .then(
                                if (hasPhoto) {
                                    Modifier.pointerInput(previewBitmap, 220) {
                                        detectTransformGestures { _, pan, gestureZoom, _ ->
                                            val bmp = previewBitmap ?: return@detectTransformGestures
                                            val w = bmp.width.toFloat()
                                            val h = bmp.height.toFloat()
                                            if (w <= 0f || h <= 0f) return@detectTransformGestures
                                            val newZoom = (zoom * gestureZoom).coerceIn(1f, 4f)
                                            val side = minOf(w, h) / newZoom
                                            val screenSide = size.width.toFloat().coerceAtLeast(1f)
                                            focalX = (focalX - pan.x * side / (w * screenSide)).coerceIn(0f, 1f)
                                            focalY = (focalY - pan.y * side / (h * screenSide)).coerceIn(0f, 1f)
                                            zoom = newZoom
                                        }
                                    }
                                } else {
                                    Modifier
                                },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        val bmp = previewBitmap
                        if (bmp != null) {
                            Canvas(Modifier.fillMaxSize()) {
                                val window = squareCrop(bmp.width, bmp.height, focalX, focalY, zoom)
                                val left = window.left.roundToInt().coerceIn(0, bmp.width - 1)
                                val top = window.top.roundToInt().coerceIn(0, bmp.height - 1)
                                val side = window.side.roundToInt().coerceAtLeast(1)
                                    .coerceAtMost(minOf(bmp.width - left, bmp.height - top))
                                drawImage(
                                    image = bmp,
                                    srcOffset = IntOffset(left, top),
                                    srcSize = IntSize(side, side),
                                    dstOffset = IntOffset.Zero,
                                    dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
                                    filterQuality = FilterQuality.Medium,
                                )
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.85f),
                                    radius = 3.dp.toPx(),
                                    center = Offset(size.width / 2f, size.height / 2f),
                                )
                            }
                        } else {
                            // Empty state: the photo actions live inside the square.
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Text("No photo yet", style = WWType.body, color = c.ink)
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "You can add one later.",
                                    style = WWType.labelSmall,
                                    color = c.meta,
                                )
                                Spacer(Modifier.height(12.dp))
                                SecondaryButton(
                                    text = "Choose photo",
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = choosePhoto,
                                )
                                Spacer(Modifier.height(8.dp))
                                SecondaryButton(
                                    text = "Take photo",
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = takePhoto,
                                )
                            }
                        }
                    }
                }

                if (hasPhoto) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Drag the photo to move the crop, pinch or use the slider to zoom.",
                        style = WWType.labelSmall,
                        color = c.meta,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "ZOOM ${String.format(Locale.UK, "%.1f", zoom)}×",
                            style = WWType.labelSmall,
                            color = c.meta,
                            modifier = Modifier.padding(end = 6.dp),
                        )
                        @Suppress("DEPRECATION")
                        Slider(
                            value = zoom,
                            onValueChange = { zoom = it.coerceIn(1f, 4f) },
                            valueRange = 1f..4f,
                            modifier = Modifier.weight(1f),
                            colors = SliderDefaults.colors(
                                thumbColor = c.ink,
                                activeTrackColor = c.link,
                                inactiveTrackColor = c.meta.copy(alpha = 0.4f),
                            ),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        TextAction(
                            text = "Centre and reset zoom",
                            color = c.link,
                            onClick = {
                                focalX = 0.5f
                                focalY = 0.5f
                                zoom = 1f
                            },
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SecondaryButton(text = "Choose photo", onClick = choosePhoto)
                        SecondaryButton(text = "Take photo", onClick = takePhoto)
                        TextAction(
                            text = "Remove photo",
                            color = c.danger,
                            onClick = {
                                pickedUriString = null
                                cameraUriString = null
                                removePhoto = true
                            },
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            WWTextField(
                label = "Name",
                value = name,
                onValueChange = {
                    name = it
                    if (submitted) nameError = if (it.isBlank()) "Add a name for this watch." else null
                },
                placeholder = "e.g. Seiko 5 Sports",
                required = true,
                error = nameError,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(12.dp))
            Text(
                text = "TYPE *",
                style = WWType.label,
                color = if (customTypeError != null) c.danger else c.meta,
            )
            Spacer(Modifier.height(6.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                WATCH_TYPES.forEach { type ->
                    WWChip(
                        text = type.label,
                        selected = selectedType == type,
                        onClick = {
                            typeName = type.name
                            if (type != WatchType.OTHER && submitted) customTypeError = null
                        },
                    )
                }
            }
            if (selectedType == WatchType.OTHER) {
                Spacer(Modifier.height(10.dp))
                WWTextField(
                    label = "Type name",
                    value = customType,
                    onValueChange = {
                        customType = it
                        if (submitted) customTypeError = if (it.isBlank()) "Name the type." else null
                    },
                    placeholder = "e.g. Tuning fork",
                    required = true,
                    error = customTypeError,
                )
            }

            FormGap()
            WWTextField(
                label = "Brand",
                value = brand,
                onValueChange = { brand = it },
                placeholder = "e.g. Seiko",
            )
            FormGap()
            WWTextField(
                label = "Model / reference",
                value = model,
                onValueChange = { model = it },
                placeholder = "e.g. SRPD55K1",
            )
            FormGap()
            WWTextField(
                label = "Nickname",
                value = nickname,
                onValueChange = { nickname = it },
                placeholder = "e.g. The daily beater",
            )
            FormGap()
            WWTextField(
                label = "Movement caliber",
                value = caliber,
                onValueChange = { caliber = it },
                placeholder = "e.g. 4R36",
            )
            FormGap()
            WWTextField(
                label = "Case size",
                value = caseSize,
                onValueChange = { caseSize = it },
                placeholder = "e.g. 42.5 mm",
            )
            FormGap()
            WWTextField(
                label = "Acquired date (YYYY-MM-DD)",
                value = acquiredDate,
                onValueChange = {
                    acquiredDate = it
                    if (submitted) {
                        acquiredError = if (it.isNotBlank() && parseIsoDate(it) == null) {
                            "Use a date like 2024-05-17."
                        } else {
                            null
                        }
                    }
                },
                placeholder = "Optional",
                error = acquiredError,
            )
            FormGap()
            WWTextField(
                label = "Date added (YYYY-MM-DD)",
                value = dateAdded,
                onValueChange = {
                    dateAdded = it
                    if (submitted) {
                        dateAddedError = if (parseIsoDate(it) == null) "Use a date like 2024-05-17." else null
                    }
                },
                error = dateAddedError,
                placeholder = today.toString(),
            )
            FormGap()
            WWTextField(
                label = "Notes",
                value = notes,
                onValueChange = { notes = it },
                placeholder = "e.g. Serviced, strap size, anything worth remembering",
                singleLine = false,
                minLines = 3,
            )

            Spacer(Modifier.height(18.dp))
            PrimaryButton(
                text = if (isEditing) "Save changes" else "Add watch",
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    submitted = true
                    if (!validate()) return@PrimaryButton
                    val draft = Watch(
                        id = existing?.id ?: newId(),
                        name = name.trim(),
                        type = selectedType,
                        customType = if (selectedType == WatchType.OTHER) customType.trim() else "",
                        brand = brand.trim(),
                        model = model.trim(),
                        nickname = nickname.trim(),
                        caliber = caliber.trim(),
                        caseSize = caseSize.trim(),
                        acquiredDate = parseIsoDate(acquiredDate)?.toString(),
                        dateAdded = parseIsoDate(dateAdded)?.toString() ?: today.toString(),
                        notes = notes.trim(),
                        coverPhotoId = existing?.coverPhotoId,
                        removed = existing?.removed ?: false,
                        removedAt = existing?.removedAt,
                        createdAt = existing?.createdAt ?: 0L,
                        updatedAt = 0L,
                    )
                    onSave(draft, pickedUri, removePhoto && pickedUri == null, focalX, focalY, zoom)
                    onBack()
                },
            )
        }
    }
}

@Composable
private fun FormGap() {
    Spacer(Modifier.height(12.dp))
}
