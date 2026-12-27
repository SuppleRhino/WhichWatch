package com.supplerhino.whichwatch.ui.screens

import android.app.TimePickerDialog
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.supplerhino.whichwatch.data.AppData
import com.supplerhino.whichwatch.data.BackupCodec
import com.supplerhino.whichwatch.data.MAX_DUST_THRESHOLD_DAYS
import com.supplerhino.whichwatch.data.MAX_SELL_THRESHOLD_MONTHS
import com.supplerhino.whichwatch.data.MIN_DUST_THRESHOLD_DAYS
import com.supplerhino.whichwatch.data.MIN_SELL_THRESHOLD_MONTHS
import com.supplerhino.whichwatch.data.ThemeMode
import com.supplerhino.whichwatch.data.activeWatches
import com.supplerhino.whichwatch.data.formatMinutes
import com.supplerhino.whichwatch.data.sellThresholdValid
import com.supplerhino.whichwatch.ui.components.MarkerKeyPanel
import com.supplerhino.whichwatch.ui.components.PrimaryButton
import com.supplerhino.whichwatch.ui.components.SecondaryButton
import com.supplerhino.whichwatch.ui.components.SubTopBar
import com.supplerhino.whichwatch.ui.components.WWChip
import com.supplerhino.whichwatch.ui.components.WWPanel
import com.supplerhino.whichwatch.ui.components.WWTextField
import com.supplerhino.whichwatch.ui.theme.WWTheme
import com.supplerhino.whichwatch.ui.theme.WWType

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    data: AppData,
    onBack: () -> Unit,
    onSetTheme: (ThemeMode) -> Unit,
    onSetReminderEnabled: (Boolean) -> Unit,
    onSetNotificationTime: (Int) -> Unit,
    onSaveThresholds: (Int, Int) -> Unit,
    onExport: (Uri) -> Unit,
    onImport: (Uri) -> Unit,
) {
    val c = WWTheme.colors
    val context = LocalContext.current
    val settings = data.settings

    var dustText by rememberSaveable(settings.dustThresholdDays) {
        mutableStateOf(settings.dustThresholdDays.toString())
    }
    var sellText by rememberSaveable(settings.sellThresholdMonths) {
        mutableStateOf(settings.sellThresholdMonths.toString())
    }
    var thresholdsError by rememberSaveable { mutableStateOf<String?>(null) }

    val activeCount = data.activeWatches().size
    val removedCount = data.watches.count { it.removed }
    val watchesCountText = buildString {
        append(activeCount)
        append(if (activeCount == 1) " watch" else " watches")
        if (removedCount > 0) append(" ($removedCount removed)")
    }
    val wearDaysCountText = "${data.wearDays.size} wear-${if (data.wearDays.size == 1) "day" else "days"}"
    val photosCountText = "${data.photos.size} photo${if (data.photos.size == 1) "" else "s"}"

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument(BackupCodec.MIME_TYPE),
    ) { uri ->
        if (uri != null) onExport(uri)
    }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) onImport(uri)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
    ) {
        SubTopBar(title = "Settings", onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 14.dp, bottom = 28.dp),
        ) {
            Text("APPEARANCE", style = WWType.label, color = c.meta)
            Spacer(Modifier.height(8.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ThemeMode.entries.forEach { mode ->
                    WWChip(
                        text = mode.label,
                        selected = settings.theme == mode,
                        minHeight = 48.dp,
                        onClick = { onSetTheme(mode) },
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Follow system uses Mint Dial in light mode and Deep Petrol in dark mode.",
                style = WWType.labelSmall,
                color = c.meta,
            )

            Spacer(Modifier.height(20.dp))
            WWPanel(Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Daily reminder", style = WWType.title, color = c.ink)
                        Text(
                            text = "One question a day, only if nothing is logged yet.",
                            style = WWType.labelSmall,
                            color = c.meta,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Switch(
                        checked = settings.reminderEnabled,
                        onCheckedChange = onSetReminderEnabled,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = c.ctaText,
                            checkedTrackColor = c.ctaBg,
                            checkedBorderColor = c.ctaBg,
                            uncheckedThumbColor = c.meta,
                            uncheckedTrackColor = c.control,
                            uncheckedBorderColor = c.cardEdge,
                        ),
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Reminder time", style = WWType.title, color = c.ink)
                        Text(
                            text = "Tap the time to change it.",
                            style = WWType.labelSmall,
                            color = c.meta,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    SecondaryButton(
                        text = formatMinutes(settings.notificationMinutes),
                        minHeight = 48.dp,
                        onClick = {
                            TimePickerDialog(
                                context,
                                { _, hour, minute -> onSetNotificationTime(hour * 60 + minute) },
                                settings.notificationMinutes / 60,
                                settings.notificationMinutes % 60,
                                true,
                            ).show()
                        },
                    )
                }
                if (!settings.reminderEnabled) {
                    Text(
                        text = "Reminders are off. Turn this on to get the daily question.",
                        style = WWType.labelSmall,
                        color = c.meta,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            Text("THRESHOLDS", style = WWType.label, color = c.meta)
            Spacer(Modifier.height(8.dp))
            WWTextField(
                label = "Collecting dust after (days)",
                value = dustText,
                onValueChange = { value ->
                    dustText = value.filter { it.isDigit() }.take(3)
                    thresholdsError = null
                },
                placeholder = "30",
                keyboardType = KeyboardType.Number,
            )
            Spacer(Modifier.height(10.dp))
            WWTextField(
                label = "Should these be sold after (months)",
                value = sellText,
                onValueChange = { value ->
                    sellText = value.filter { it.isDigit() }.take(4)
                    thresholdsError = null
                },
                placeholder = "6",
                keyboardType = KeyboardType.Number,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Collecting dust: over ${settings.dustThresholdDays} days. Sell prompt: over ${settings.sellThresholdMonths} calendar months.",
                style = WWType.labelSmall,
                color = c.meta,
            )
            if (thresholdsError != null) {
                Spacer(Modifier.height(4.dp))
                Text(thresholdsError!!, style = WWType.bodySmall, color = c.danger)
            }
            Spacer(Modifier.height(10.dp))
            PrimaryButton(
                text = "Save thresholds",
                minHeight = 48.dp,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val dust = dustText.toIntOrNull()
                    val sell = sellText.toIntOrNull()
                    thresholdsError = when {
                        dust == null || dust < MIN_DUST_THRESHOLD_DAYS || dust > MAX_DUST_THRESHOLD_DAYS ->
                            "Enter a dust threshold from $MIN_DUST_THRESHOLD_DAYS to $MAX_DUST_THRESHOLD_DAYS days."
                        sell == null || sell < MIN_SELL_THRESHOLD_MONTHS || sell > MAX_SELL_THRESHOLD_MONTHS ->
                            "Enter a sell threshold from $MIN_SELL_THRESHOLD_MONTHS to $MAX_SELL_THRESHOLD_MONTHS months."
                        !sellThresholdValid(dust, sell) ->
                            "The sell threshold must be later than the dust threshold."
                        else -> null
                    }
                    if (thresholdsError == null) onSaveThresholds(dust!!, sell!!)
                },
            )

            Spacer(Modifier.height(20.dp))
            Text("DATA", style = WWType.label, color = c.meta)
            Spacer(Modifier.height(6.dp))
            Text(
                text = "$watchesCountText · $wearDaysCountText · $photosCountText",
                style = WWType.labelSmall,
                color = c.meta,
            )
            Spacer(Modifier.height(8.dp))
            SecondaryButton(
                text = "Export backup",
                minHeight = 48.dp,
                modifier = Modifier.fillMaxWidth(),
                onClick = { exportLauncher.launch(BackupCodec.defaultFileName()) },
            )
            Text(
                text = "Saves one file with your watches, wear history, photos and settings.",
                style = WWType.labelSmall,
                color = c.meta,
                modifier = Modifier.padding(top = 4.dp, bottom = 8.dp),
            )
            SecondaryButton(
                text = "Import backup",
                minHeight = 48.dp,
                modifier = Modifier.fillMaxWidth(),
                onClick = { importLauncher.launch(arrayOf("*/*")) },
            )
            Text(
                text = "Choose a WhichWatch backup file. You'll see what's inside before anything is replaced.",
                style = WWType.labelSmall,
                color = c.meta,
                modifier = Modifier.padding(top = 4.dp),
            )

            Spacer(Modifier.height(20.dp))
            MarkerKeyPanel()

            Spacer(Modifier.height(18.dp))
            WWPanel(Modifier.fillMaxWidth()) {
                Text("WhichWatch 0.1.0", style = WWType.title, color = c.ink)
                Text(
                    text = "No internet permission. Everything stays on this phone.",
                    style = WWType.bodySmall,
                    color = c.body,
                    modifier = Modifier.padding(top = 4.dp),
                )
                Text(
                    text = "Backups are files you choose with the system file picker.",
                    style = WWType.labelSmall,
                    color = c.meta,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}
